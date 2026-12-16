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
        EditText date=new EditText(this); date.setHint(getString(R.string.ui_ae0aae31b3));date.setInputType(InputType.TYPE_CLASS_DATETIME|InputType.TYPE_DATETIME_VARIATION_DATE);p.addView(date);
        EditText time=new EditText(this);time.setHint(getString(R.string.ui_55ce6d040a));time.setInputType(InputType.TYPE_CLASS_DATETIME|InputType.TYPE_DATETIME_VARIATION_TIME);p.addView(time);
        if(existing!=null){date.setText(existing.date);time.setText(existing.time);}
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(existing==null?getString(R.string.ui_4da3b311b7):getString(R.string.ui_8549e7ed52))
                .setView(p).setPositiveButton(getString(R.string.ui_b4d30cae52),null).setNegativeButton(getString(R.string.ui_8fbe9b75cb),null).create();
        dialog.setOnShowListener(v->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(b->{
            String d=BookingsUtils.normalizeDate(date.getText().toString()),t=BookingsUtils.normalizeTime(time.getText().toString());
            if(d.isEmpty()){date.setError(getString(R.string.ui_4e385ad1d8));return;} if(t.isEmpty()){time.setError(getString(R.string.ui_8b49289836));return;}
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
            Task<Void> task=existing==null?model.addSlot(d,t):model.editSlot(existing.id,d,t);
            task.addOnSuccessListener(this,x->{dialog.dismiss();toast(getString(R.string.ui_14ffed00a3));})
                    .addOnFailureListener(this,e->{dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);toast(getString(R.string.ui_e7088ed1b0)+e.getLocalizedMessage());});
        }));dialog.show();
    }

    private void schedule(){
        model.freeSlots().addOnSuccessListener(this,slots->{
            if(slots.isEmpty()){toast(getString(R.string.ui_6c6f12fa7c));return;}
            String[] names=new String[slots.size()];for(int i=0;i<names.length;i++)names[i]=slots.get(i).toString();
            new AlertDialog.Builder(this).setTitle(getString(R.string.ui_ec9a8dd11d)).setItems(names,(d,i)->slotCard(slots.get(i)))
                    .setNeutralButton(getString(R.string.ui_03e67b8993),(d,w)->confirmBulk(slots))
                    .setNegativeButton(getString(R.string.ui_a7a4033657),null).show();
        }).addOnFailureListener(this,e->toast(getString(R.string.ui_f4e36e01b8)));
    }

    private void confirmBulk(List<TimeSlot> slots) {
        new AlertDialog.Builder(this).setTitle(getString(R.string.ui_f05fc5551e))
                .setMessage(getString(R.string.ui_128c5003e2))
                .setPositiveButton(getString(R.string.ui_be99b13612),(d,w)->removeFreeSlots(slots)).setNegativeButton(getString(R.string.ui_8fbe9b75cb),null).show();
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
            toast(getString(R.string.ui_06a69203dc)+deleted+getString(R.string.ui_adf4a7267d)+failed);
        });
    }

    private void slotCard(TimeSlot slot){
        new AlertDialog.Builder(this).setTitle(slot.toString()).setPositiveButton(getString(R.string.ui_b8b151d417),(d,w)->slotEditor(slot))
                .setNeutralButton(getString(R.string.ui_be99b13612),(d,w)->new AlertDialog.Builder(this).setTitle(getString(R.string.ui_270fc2c68f))
                        .setPositiveButton(getString(R.string.ui_be99b13612),(dd,ww)->model.deleteSlot(slot.id).addOnSuccessListener(this,done->toast(done?getString(R.string.ui_5d28dcdf3d):getString(R.string.ui_d756de0f21)))
                                .addOnFailureListener(this,e->toast(getString(R.string.ui_d6dfdb90bb)))).setNegativeButton(getString(R.string.ui_8fbe9b75cb),null).show())
                .setNegativeButton(getString(R.string.ui_a7a4033657),null).show();
    }

    private void catalog(){
        model.seed().addOnSuccessListener(this,v->model.services().addOnSuccessListener(this,this::showServices)
                .addOnFailureListener(this,e->toast(getString(R.string.ui_1f54e0bf31))))
                .addOnFailureListener(this,e->toast(getString(R.string.ui_bee7db7aa7)));
    }
    private void showServices(List<SalonService> values){
        String[] names=new String[values.size()];
        for(int i=0;i<names.length;i++)names[i]=values.get(i).name+(values.get(i).active?"":getString(R.string.ui_38314a9a3b));
        new AlertDialog.Builder(this).setTitle(getString(R.string.ui_95d1c98063)).setItems(names,(d,i)->serviceCard(values.get(i)))
                .setPositiveButton(getString(R.string.ui_71038c53bb),(d,w)->serviceEditor(null)).setNegativeButton(getString(R.string.ui_a7a4033657),null).show();
    }
    private void serviceCard(SalonService service){
        AlertDialog.Builder dialog=new AlertDialog.Builder(this).setTitle(service.name)
                .setPositiveButton(getString(R.string.ui_59792556fd),(d,w)->serviceEditor(service))
                .setNegativeButton(getString(R.string.ui_1a9fb1f3cf),(d,w)->catalog());
        if(service.active)dialog.setNeutralButton(getString(R.string.ui_0a2a4b8377),(d,w)->new AlertDialog.Builder(this).setTitle(getString(R.string.ui_e2bdb92d5f))
                .setMessage(getString(R.string.ui_97949a5067)).setPositiveButton(getString(R.string.ui_0a2a4b8377),(dd,ww)->model.retireService(service.id)
                        .addOnSuccessListener(this,v->catalog()).addOnFailureListener(this,e->toast(getString(R.string.ui_354f0fb38a))))
                .setNegativeButton(getString(R.string.ui_8fbe9b75cb),null).show());
        dialog.show();
    }
    private void serviceEditor(SalonService service){
        LinearLayout p=form();EditText name=new EditText(this);name.setHint(getString(R.string.ui_2d0055c9ac));p.addView(name);
        CheckBox active=new CheckBox(this);active.setText(getString(R.string.ui_b9df14d553));active.setChecked(service==null||service.active);
        if(service!=null){name.setText(service.name);p.addView(active);}
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(getString(R.string.ui_629f17f3b6)).setView(p)
                .setPositiveButton(getString(R.string.ui_b4d30cae52),null).setNegativeButton(getString(R.string.ui_8fbe9b75cb),null).create();
        dialog.setOnShowListener(v->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(b->{
            String value=name.getText().toString().trim();
            if(value.isEmpty()||value.length()>80){name.setError(getString(R.string.ui_18fcb0eec6));return;}
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
            Task<?> task=service==null?model.addService(value):model.updateService(service.id,value,active.isChecked());
            task.addOnSuccessListener(this,x->{dialog.dismiss();catalog();})
                    .addOnFailureListener(this,e->{dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);toast(getString(R.string.ui_354f0fb38a));});
        }));dialog.show();
    }
    private void toast(String text){Toast.makeText(this,text,Toast.LENGTH_LONG).show();}
}
