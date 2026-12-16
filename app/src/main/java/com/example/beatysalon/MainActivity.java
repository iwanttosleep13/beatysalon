package com.example.beatysalon;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.beatysalon.data.*;
import com.example.beatysalon.ui.CatalogViewModel;
import java.util.List;

/** Client menu renders enabled services from the catalog. */
public class MainActivity extends AppCompatActivity {
    private LinearLayout services;
    private CatalogViewModel model;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        services=findViewById(R.id.serviceContainer);
        model=new ViewModelProvider(this).get(CatalogViewModel.class);
        findViewById(R.id.buttonAvailableDates).setOnClickListener(v->open(AvailableDatesActivity.class));
        findViewById(R.id.buttonRecords).setOnClickListener(v->open(MyBookingActivity.class));
        findViewById(R.id.buttonBack).setOnClickListener(v->finish());
    }
    @Override protected void onResume() {
        super.onResume();
        model.load().addOnSuccessListener(this,value->render(value.isEmpty()?ServiceRepository.defaults():value))
                .addOnFailureListener(this,e->{
                    services.removeAllViews();TextView text=new TextView(this);
                    text.setText("Не удалось загрузить услуги. Проверьте подключение.");text.setTextColor(0xFFE3DBC6);
                    services.addView(text);
                });
    }
    private void render(List<SalonService> list) {
        services.removeAllViews();
        for(SalonService service:list) if(service.active){
            Button button=new Button(this);button.setText(service.name);button.setTextColor(0xFFFFFFFF);
            button.setTextSize(17);button.setBackgroundTintList(ColorStateList.valueOf(0xFF85865B));
            LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,-2);
            params.bottomMargin=(int)(12*getResources().getDisplayMetrics().density);button.setLayoutParams(params);
            button.setOnClickListener(v->{
                Intent i=new Intent(this,BookingActivity.class);
                i.putExtra("service",service.name);i.putExtra("serviceId",service.id);startActivity(i);
            });
            services.addView(button);
        }
        if(services.getChildCount()==0){
            TextView empty=new TextView(this);empty.setText("Пока нет доступных услуг");empty.setTextColor(0xFFE3DBC6);services.addView(empty);
        }
    }
    private void open(Class<?> screen){startActivity(new Intent(this,screen));}
}
