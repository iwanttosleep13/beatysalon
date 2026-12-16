package com.example.beatysalon;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.beatysalon.data.*;
import com.example.beatysalon.ui.AdminViewModel;
import com.google.android.gms.tasks.Task;
import java.util.List;

/** Master cabinet: manage schedule, catalog, bookings and statistics. */
public class AdminActivity extends AppCompatActivity {
    private AdminViewModel model;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_admin);
        model=new ViewModelProvider(this).get(AdminViewModel.class);
        findViewById(R.id.buttonBack).setOnClickListener(v->finish());
        findViewById(R.id.buttonAddTime).setOnClickListener(v->slotEditor(null));
        findViewById(R.id.buttonDeleteTime).setOnClickListener(v->schedule());
        findViewById(R.id.buttonBookings).setOnClickListener(v->startActivity(new Intent(this,AdminBookingsActivity.class)));
        findViewById(R.id.buttonServices).setOnClickListener(v->catalog());
        findViewById(R.id.buttonStatistics).setOnClickListener(v->startActivity(new Intent(this,StatisticsActivity.class)));
    }

    private LinearLayout form(){
        LinearLayout p=new LinearLayout(this);p.setOrientation(LinearLayout.VERTICAL);p.setPadding(32,16,32,8);return p;
    }

    private void slotEditor(TimeSlot existing) {
        LinearLayout p=form();
        EditText date=new EditText(this); date.setHint("Дата, например 2.11.2026");date.setInputType(InputType.TYPE_CLASS_DATETIME|InputType.TYPE_DATETIME_VARIATION_DATE);p.addView(date);
        EditText time=new EditText(this);time.setHint("Время, например 7:00");time.setInputType(InputType.TYPE_CLASS_DATETIME|InputType.TYPE_DATETIME_VARIATION_TIME);p.addView(time);
        if(existing!=null){date.setText(existing.date);time.setText(existing.time);}
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(existing==null?"Добавить время":"Изменить время")
                .setView(p).setPositiveButton("Сохранить",null).setNegativeButton("Отмена",null).create();
        dialog.setOnShowListener(v->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(b->{
            String d=BookingsUtils.normalizeDate(date.getText().toString()),t=BookingsUtils.normalizeTime(time.getText().toString());
            if(d.isEmpty()){date.setError("Некорректная дата");return;} if(t.isEmpty()){time.setError("Некорректное время");return;}
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
            Task<Void> task=existing==null?model.addSlot(d,t):model.editSlot(existing.id,d,t);
            task.addOnSuccessListener(this,x->{dialog.dismiss();toast("Расписание сохранено");})
                    .addOnFailureListener(this,e->{dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);toast("Ошибка сохранения: "+e.getLocalizedMessage());});
        }));dialog.show();
    }

    private void schedule(){
        model.freeSlots().addOnSuccessListener(this,slots->{
            if(slots.isEmpty()){toast("Свободных окон нет");return;}
            String[] names=new String[slots.size()];for(int i=0;i<names.length;i++)names[i]=slots.get(i).toString();
            new AlertDialog.Builder(this).setTitle("Свободное время").setItems(names,(d,i)->slotCard(slots.get(i)))
                    .setNeutralButton("Удалить все",(d,w)->confirmBulk(slots))
                    .setNegativeButton("Закрыть",null).show();
        }).addOnFailureListener(this,e->toast("Ошибка загрузки расписания"));
    }

    private void confirmBulk(List<TimeSlot> slots) {
        new AlertDialog.Builder(this).setTitle("Удалить все свободные окна?")
                .setMessage("Занятые окна останутся в расписании")
                .setPositiveButton("Удалить",(d,w)->removeFreeSlots(slots)).setNegativeButton("Отмена",null).show();
    }

    private void removeFreeSlots(List<TimeSlot> slots) {
        java.util.List<Task<Boolean>> operations=new java.util.ArrayList<>();
        for(TimeSlot slot:slots)operations.add(model.deleteSlot(slot.id));
        com.google.android.gms.tasks.Tasks.whenAllComplete(operations).addOnSuccessListener(this,results->{
            int deleted=0, failed=0;
            for(Task<Boolean> item:operations) {
                if(!item.isSuccessful())failed++;
                else if(Boolean.TRUE.equals(item.getResult()))deleted++;
            }
            toast("Удалено окон: "+deleted+". Ошибок: "+failed);
        });
    }

    private void slotCard(TimeSlot slot){
        new AlertDialog.Builder(this).setTitle(slot.toString()).setPositiveButton("Изменить",(d,w)->slotEditor(slot))
                .setNeutralButton("Удалить",(d,w)->new AlertDialog.Builder(this).setTitle("Удалить свободное время?")
                        .setPositiveButton("Удалить",(dd,ww)->model.deleteSlot(slot.id).addOnSuccessListener(this,done->toast(done?"Время удалено":"Время уже занято или удалено"))
                                .addOnFailureListener(this,e->toast("Ошибка удаления"))).setNegativeButton("Отмена",null).show())
                .setNegativeButton("Закрыть",null).show();
    }

    private void catalog(){
        model.seed().addOnSuccessListener(this,v->model.services().addOnSuccessListener(this,this::showServices)
                .addOnFailureListener(this,e->toast("Ошибка загрузки услуг")))
                .addOnFailureListener(this,e->toast("Не удалось подготовить каталог услуг"));
    }
    private void showServices(List<SalonService> values){
        String[] names=new String[values.size()];
        for(int i=0;i<names.length;i++)names[i]=values.get(i).name+(values.get(i).active?"":" (скрыта)");
        new AlertDialog.Builder(this).setTitle("Справочник услуг").setItems(names,(d,i)->serviceCard(values.get(i)))
                .setPositiveButton("Добавить",(d,w)->serviceEditor(null)).setNegativeButton("Закрыть",null).show();
    }
    private void serviceCard(SalonService service){
        AlertDialog.Builder dialog=new AlertDialog.Builder(this).setTitle(service.name)
                .setPositiveButton("Редактировать",(d,w)->serviceEditor(service))
                .setNegativeButton("Назад",(d,w)->catalog());
        if(service.active)dialog.setNeutralButton("Скрыть",(d,w)->new AlertDialog.Builder(this).setTitle("Скрыть услугу?")
                .setMessage("Существующие записи сохранятся").setPositiveButton("Скрыть",(dd,ww)->model.retireService(service.id)
                        .addOnSuccessListener(this,v->catalog()).addOnFailureListener(this,e->toast("Ошибка сохранения")))
                .setNegativeButton("Отмена",null).show());
        dialog.show();
    }
    private void serviceEditor(SalonService service){
        LinearLayout p=form();EditText name=new EditText(this);name.setHint("Название услуги");p.addView(name);
        CheckBox active=new CheckBox(this);active.setText("Доступна для записи");active.setChecked(service==null||service.active);
        if(service!=null){name.setText(service.name);p.addView(active);}
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Услуга").setView(p)
                .setPositiveButton("Сохранить",null).setNegativeButton("Отмена",null).create();
        dialog.setOnShowListener(v->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(b->{
            String value=name.getText().toString().trim();
            if(value.isEmpty()||value.length()>80){name.setError("Введите название до 80 символов");return;}
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
            Task<?> task=service==null?model.addService(value):model.updateService(service.id,value,active.isChecked());
            task.addOnSuccessListener(this,x->{dialog.dismiss();catalog();})
                    .addOnFailureListener(this,e->{dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);toast("Ошибка сохранения");});
        }));dialog.show();
    }
    private void toast(String text){Toast.makeText(this,text,Toast.LENGTH_LONG).show();}
}
