package com.example.beatysalon.ui;

import androidx.lifecycle.ViewModel;
import com.example.beatysalon.data.SalonService;
import com.example.beatysalon.data.ServiceRepository;
import com.google.android.gms.tasks.Task;
import java.util.List;

public final class CatalogViewModel extends ViewModel {
    private final ServiceRepository repository = new ServiceRepository();
    public Task<List<SalonService>> load() { return repository.list(); }
}
