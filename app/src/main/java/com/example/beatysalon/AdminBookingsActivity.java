package com.example.beatysalon;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.beatysalon.data.*;
import com.example.beatysalon.ui.BookingListViewModel;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/** Master list, search, service filter, details, rescheduling and cancellation. */
public class AdminBookingsActivity extends AppCompatActivity {
    private LinearLayout container;
    private EditText search;
    private Spinner filter;
    private CheckBox newest;
    private BookingListViewModel model;
    private final List<String> options = new ArrayList<>();
    private String restoreService = "";

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_admin_bookings);
        model = new ViewModelProvider(this).get(BookingListViewModel.class);
        container = findViewById(R.id.containerBookings);
        search = findViewById(R.id.searchBookings);
        filter = findViewById(R.id.filterService);
        newest = findViewById(R.id.newestFirst);
        if (state != null) restoreService = state.getString("serviceFilter","");
        findViewById(R.id.buttonBack).setOnClickListener(v -> finish());
        configureFilters();
        model.records().observe(this, this::updateServices);
        model.loading().observe(this, loading -> { if (loading) message(getString(R.string.ui_1491257b12)); else render(); });
        model.error().observe(this, error -> { if (error != null) toast(getString(R.string.ui_da649c6428)); });
        model.refresh();
    }

    private void configureFilters() {
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s,int start,int count,int after) {}
            public void onTextChanged(CharSequence s,int start,int before,int count) { render(); }
            public void afterTextChanged(Editable e) {}
        });
        newest.setOnCheckedChangeListener((b,v) -> render());
        filter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p,android.view.View v,int pos,long id) { render(); }
            public void onNothingSelected(AdapterView<?> p) {}
        });
    }

    private String selectedService() {
        int i = filter.getSelectedItemPosition();
        return i > 0 && i < options.size() ? options.get(i) : "";
    }

    private void updateServices(List<BookingRecord> records) {
        String keep = restoreService.isEmpty() ? selectedService() : restoreService;
        restoreService = "";
        TreeSet<String> names = new TreeSet<>();
        for (BookingRecord b : records) if (!b.service.isEmpty()) names.add(b.service);
        options.clear(); options.add(getString(R.string.ui_f35cd51b8c)); options.addAll(names);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        filter.setAdapter(adapter);
        int i=options.indexOf(keep); filter.setSelection(i < 0 ? 0 : i);
        render();
    }

    private void render() {
        if (Boolean.TRUE.equals(model.loading().getValue())) return;
        List<BookingRecord> list = model.filter(search.getText().toString(),selectedService(),newest.isChecked());
        container.removeAllViews();
        if (list.isEmpty()) { message(getString(R.string.ui_4552ed79cb)); return; }
        for (BookingRecord record : list) addRow(record);
    }

    private void message(String text) {
        container.removeAllViews(); TextView view = new TextView(this);
        view.setText(text); view.setTextSize(18); view.setTextColor(0xFF30382B); container.addView(view);
    }

    private String details(BookingRecord b) {
        return getString(R.string.ui_60de379410)+b.service+getString(R.string.ui_6a9a1e08d5)+b.name+getString(R.string.ui_76ace56a19)+b.date+getString(R.string.ui_d997dd55d9)+b.time;
    }

    private void addRow(BookingRecord record) {
        Button item = new Button(this);
        item.setText(record.date+" "+record.time+" — "+record.name+" / "+record.service);
        item.setAllCaps(false); item.setTextColor(0xFFFFFFFF);
        item.setBackgroundTintList(ColorStateList.valueOf(0xFF596044));
        item.setOnClickListener(v -> showCard(record));
        container.addView(item);
    }

    private void showCard(BookingRecord record) {
        new AlertDialog.Builder(this).setTitle(getString(R.string.ui_68400db285)).setMessage(details(record))
                .setPositiveButton(getString(R.string.ui_59792556fd),(d,w) -> loadEdit(record))
                .setNeutralButton(getString(R.string.ui_be99b13612),(d,w) -> confirmDelete(record))
                .setNegativeButton(getString(R.string.ui_a7a4033657),null).show();
    }

    private void confirmDelete(BookingRecord record) {
        new AlertDialog.Builder(this).setTitle(getString(R.string.ui_2612e4b281)).setMessage(details(record))
                .setPositiveButton(getString(R.string.ui_be99b13612),(d,w) -> model.cancel(record.id)
                        .addOnSuccessListener(this,x -> { toast(getString(R.string.ui_d3a870f90c)); model.refresh(); })
                        .addOnFailureListener(this,e -> toast(getString(R.string.ui_d6dfdb90bb))))
                .setNegativeButton(getString(R.string.ui_8fbe9b75cb),null).show();
    }

    private void loadEdit(BookingRecord record) {
        model.freeSlots().addOnSuccessListener(this,slots ->
                model.services().addOnSuccessListener(this,services -> editDialog(record,slots,services))
                        .addOnFailureListener(this,e -> editDialog(record,slots,ServiceRepository.defaults())))
                .addOnFailureListener(this,e -> toast(getString(R.string.ui_a46b3b587d)));
    }

    private void editDialog(BookingRecord record,List<TimeSlot> free,List<SalonService> all) {
        LinearLayout form = new LinearLayout(this); form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(32,16,32,8);
        EditText name = new EditText(this); name.setHint(getString(R.string.ui_0e1206b8f8)); name.setText(record.name); form.addView(name);
        List<SalonService> services=new ArrayList<>();
        services.add(new SalonService(record.serviceId,record.service,true));
        for(SalonService s:all) if(s.active && !s.id.equals(record.serviceId) && !s.name.equals(record.service)) services.add(s);
        Spinner service=new Spinner(this); service.setAdapter(adapter(services)); form.addView(service);
        List<TimeSlot> slots=new ArrayList<>();
        slots.add(new TimeSlot(record.slotId,record.date,record.time,true)); slots.addAll(free);
        Spinner slot=new Spinner(this); slot.setAdapter(adapter(slots)); form.addView(slot);
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle(getString(R.string.ui_640cfbbfd7)).setView(form)
                .setPositiveButton(getString(R.string.ui_b4d30cae52),null).setNegativeButton(getString(R.string.ui_8fbe9b75cb),null).create();
        dialog.setOnShowListener(v -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(click -> {
            String client=name.getText().toString().trim();
            if(!BookingsUtils.isNameValid(client)){name.setError(getString(R.string.ui_40ad10f748));return;}
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
            model.update(record.id,client,(SalonService)service.getSelectedItem(),
                    slot.getSelectedItemPosition()==0?null:(TimeSlot)slot.getSelectedItem())
                    .addOnSuccessListener(this,x->{dialog.dismiss();toast(getString(R.string.ui_0c88a4bf37));model.refresh();})
                    .addOnFailureListener(this,e->{dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);toast(getString(R.string.ui_e7088ed1b0)+e.getLocalizedMessage());});
        }));
        dialog.show();
    }

    private <T> ArrayAdapter<T> adapter(List<T> values) {
        ArrayAdapter<T> a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,values);
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);return a;
    }
    @Override protected void onSaveInstanceState(Bundle state) { state.putString("serviceFilter",selectedService());super.onSaveInstanceState(state); }
    private void toast(String text) { Toast.makeText(this,text,Toast.LENGTH_LONG).show(); }
}
