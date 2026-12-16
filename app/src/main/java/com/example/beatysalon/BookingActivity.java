package com.example.beatysalon;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.beatysalon.data.*;
import com.example.beatysalon.ui.BookingViewModel;
import java.util.ArrayList;
import java.util.List;

/** Client booking form: selection is preserved on configuration changes. */
public class BookingActivity extends AppCompatActivity {
    private EditText name;
    private Spinner dates, times;
    private Button submit;
    private BookingViewModel model;
    private SalonService service;
    private List<TimeSlot> slots = new ArrayList<>(), selected = new ArrayList<>();
    private List<String> dateValues = new ArrayList<>();
    private String restoreDate = "", restoreTime = "";
    private boolean submitting;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_booking);
        name = findViewById(R.id.editName);
        dates = findViewById(R.id.spinnerDate);
        times = findViewById(R.id.spinnerTime);
        submit = findViewById(R.id.buttonBooking);
        model = new ViewModelProvider(this).get(BookingViewModel.class);
        String title = getIntent().getStringExtra("service");
        String id = getIntent().getStringExtra("serviceId");
        service = new SalonService(id == null ? ServiceRepository.defaultId(title) : id,
                title == null ? "" : title, true);
        if (state != null) {
            restoreDate = state.getString("dateSelection", "");
            restoreTime = state.getString("timeSelection", "");
        }
        findViewById(R.id.buttonBack).setOnClickListener(v -> finish());
        dates.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View v, int pos, long item) {
                showTimes(pos > 0 && pos <= dateValues.size() ? dateValues.get(pos-1) : "");
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
        submit.setOnClickListener(v -> book());
        load();
        if (model.pending() != null) attach(model.pending());
    }

    private void load() {
        submit.setEnabled(false);
        model.freeSlots().addOnSuccessListener(this, value -> {
            slots = value;
            dateValues.clear();
            for (TimeSlot slot : slots) if (!dateValues.contains(slot.date)) dateValues.add(slot.date);
            List<String> labels = new ArrayList<>(); labels.add("Выберите дату"); labels.addAll(dateValues);
            dates.setAdapter(adapter(labels));
            int index = dateValues.indexOf(restoreDate);
            dates.setSelection(index < 0 ? 0 : index + 1);
            showTimes(index < 0 ? "" : restoreDate);
            if (slots.isEmpty()) toast("Пока нет свободных окон");
            submit.setEnabled(!slots.isEmpty() && !submitting);
        }).addOnFailureListener(this, e -> toast("Не удалось загрузить свободные окна"));
    }

    private void showTimes(String date) {
        selected = new ArrayList<>();
        List<String> labels = new ArrayList<>(); labels.add("Выберите время");
        int restore = 0;
        for (TimeSlot slot : slots) if (slot.date.equals(date)) {
            selected.add(slot); labels.add(slot.time);
            if (slot.time.equals(restoreTime) && slot.date.equals(restoreDate)) restore = selected.size();
        }
        times.setAdapter(adapter(labels)); times.setSelection(restore);
    }

    private ArrayAdapter<String> adapter(List<String> labels) {
        ArrayAdapter<String> a = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, labels);
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return a;
    }

    private void book() {
        String client = name.getText().toString().trim();
        int index = times.getSelectedItemPosition()-1;
        if (!model.validName(client)) { name.setError("Введите имя буквами"); return; }
        if (service.id.isEmpty() || service.name.isEmpty()) { toast("Выберите услугу"); return; }
        if (submitting || index < 0 || index >= selected.size()) { toast("Выберите дату и время"); return; }
        // There is one local booking ID; prevent accidentally losing a previous booking.
        if (!getSharedPreferences("booking", MODE_PRIVATE).getString("id","").isEmpty()) {
            toast("Сначала отмените предыдущую запись в разделе «Мои записи»"); return;
        }
        attach(model.book(client,service,selected.get(index)));
    }

    private void attach(com.google.android.gms.tasks.Task<BookingRecord> pending) {
        submitting=true;submit.setEnabled(false);
        // Unscoped persist prevents loss if the screen rotates during the transaction.
        android.content.Context application=getApplicationContext();
        pending.addOnSuccessListener(record -> persist(application,record));
        pending.addOnSuccessListener(this,record -> {model.clearPending();toast("Вы успешно записались!");finish();})
                .addOnFailureListener(this,e -> {
                    model.clearPending();submitting=false;toast("Не удалось записаться: "+e.getLocalizedMessage());load();
                });
    }

    private static void persist(android.content.Context application, BookingRecord b) {
        SharedPreferences preferences = application.getSharedPreferences("booking", MODE_PRIVATE);
        preferences.edit().putString("id", b.id).putString("name",b.name)
                .putString("service",b.service).putString("date",b.date).putString("time",b.time).apply();
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        if (dates.getSelectedItemPosition() > 0 && dates.getSelectedItemPosition() <= dateValues.size())
            out.putString("dateSelection",dateValues.get(dates.getSelectedItemPosition()-1));
        int i = times.getSelectedItemPosition()-1;
        if (i >= 0 && i < selected.size()) out.putString("timeSelection",selected.get(i).time);
        super.onSaveInstanceState(out);
    }
    private void toast(String text) { Toast.makeText(this,text,Toast.LENGTH_LONG).show(); }
}
