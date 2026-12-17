package com.example.beatysalon;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.EditText;
import android.widget.TextView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.*;
import org.junit.*;
import org.junit.runner.RunWith;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.hamcrest.CoreMatchers.containsString;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;

@RunWith(AndroidJUnit4.class)
public class FirestoreAndUiTest {
    static FirebaseFirestore db;
    static Context context;
    static final String DATE = "24.12.2026", TIME = "14:00", NAME = "Тестовый клиент";
    interface Check { boolean ready() throws Exception; }
    static <T> T await(com.google.android.gms.tasks.Task<T> t) throws Exception {
        return Tasks.await(t, 20, TimeUnit.SECONDS);
    }
    static void eventually(Check check) throws Exception {
        long deadline = System.currentTimeMillis() + 25000;
        do { if (check.ready()) return; Thread.sleep(200); } while (System.currentTimeMillis() < deadline);
        fail("Expected condition was not reached");
    }
    static Map<String,Object> slot(String date, String time, boolean booked) {
        Map<String,Object> m = new HashMap<>(); m.put("date",date); m.put("time",time); m.put("isBooked",booked); return m;
    }
    static Map<String,Object> booking(String slotId) {
        Map<String,Object> m = new HashMap<>(); m.put("slotId",slotId); m.put("name",NAME); m.put("service","Маникюр"); m.put("date",DATE); m.put("time",TIME); return m;
    }
    static DocumentReference s(String id) { return db.collection("available_slots").document(id); }
    static DocumentReference b(String id) { return db.collection("bookings").document(id); }
    static DocumentSnapshot read(DocumentReference r) throws Exception { return await(r.get(Source.SERVER)); }
    static QuerySnapshot all(String collection) throws Exception { return await(db.collection(collection).get(Source.SERVER)); }
    static SharedPreferences prefs() { return context.getSharedPreferences("booking",Context.MODE_PRIVATE); }
    @BeforeClass public static void setupEmulator() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        assertEquals("Tests must NEVER access the live database", "demo-beatysalon-testing", FirebaseApp.getInstance().getOptions().getProjectId());
        db = FirebaseFirestore.getInstance();
        db.useEmulator("10.0.2.2",8080);
    }
    @Before public void reset() throws Exception {
        prefs().edit().clear().commit();
        for (String c : new String[]{"bookings","available_slots"}) {
            for (DocumentSnapshot doc : all(c)) await(doc.getReference().delete());
        }
    }
    void seedFree() throws Exception { await(s("slot1").set(slot(DATE,TIME,false))); }
    void seedBooked() throws Exception {
        await(s("slot1").set(slot(DATE,TIME,true)));
        await(b("booking1").set(booking("slot1")));
    }
    void seedPreferences() {
        prefs().edit().putString("id","booking1").putString("name",NAME).putString("service","Маникюр").putString("date",DATE).putString("time",TIME).commit();
    }
    // Eight data-contract checks with the real Firestore SDK and isolated emulator.
    @Test public void MOD01_insertAndReadSlot() throws Exception {
        seedFree(); assertEquals(DATE, read(s("slot1")).getString("date")); assertEquals(TIME,read(s("slot1")).getString("time"));
    }
    @Test public void MOD02_queryOnlyFreeSlots() throws Exception {
        seedFree(); await(s("busy").set(slot(DATE,"15:00",true)));
        QuerySnapshot q=await(db.collection("available_slots").whereEqualTo("isBooked",false).get(Source.SERVER));
        assertEquals(1,q.size()); assertEquals("slot1",q.getDocuments().get(0).getId());
    }
    @Test public void MOD03_updateBookedFlag() throws Exception {
        seedFree(); await(s("slot1").update("isBooked",true)); assertEquals(Boolean.TRUE,read(s("slot1")).getBoolean("isBooked"));
    }
    @Test public void MOD04_deleteSlot() throws Exception {
        seedFree(); await(s("slot1").delete()); assertFalse(read(s("slot1")).exists());
    }
    @Test public void MOD05_insertBookingFields() throws Exception {
        seedBooked(); DocumentSnapshot q=read(b("booking1")); assertEquals(NAME,q.getString("name")); assertEquals("Маникюр",q.getString("service")); assertEquals(DATE,q.getString("date")); assertEquals(TIME,q.getString("time"));
    }
    @Test public void MOD06_referenceResolvesSlot() throws Exception {
        seedBooked(); assertEquals(Boolean.TRUE,read(s(read(b("booking1")).getString("slotId"))).getBoolean("isBooked"));
    }
    @Test public void MOD07_uniqueDocumentIdentifiers() throws Exception {
        seedFree(); DocumentReference a=db.collection("bookings").document(), z=db.collection("bookings").document();
        await(a.set(booking("slot1"))); await(z.set(booking("slot1"))); assertNotEquals(a.getId(),z.getId()); assertEquals(2,all("bookings").size());
    }
    @Test public void MOD08_batchDeleteAndRelease() throws Exception {
        seedBooked(); WriteBatch batch=db.batch(); batch.update(s("slot1"),"isBooked",false); batch.delete(b("booking1")); await(batch.commit());
        assertFalse(read(b("booking1")).exists()); assertEquals(Boolean.FALSE,read(s("slot1")).getBoolean("isBooked"));
    }
    // Five end-to-end UI/data checks using the actual application activities.
    @Test public void INT01_bookingAndReadFromFirebase() throws Exception {
        seedFree(); Intent intent=new Intent(context,BookingActivity.class).putExtra("service","Маникюр");
        try (ActivityScenario<BookingActivity> sc=ActivityScenario.launch(intent)) {
            eventually(() -> { AtomicBoolean r=new AtomicBoolean(); sc.onActivity(a -> r.set(a.slotsLoaded && a.spinnerDate.getCount()>1)); return r.get(); });
            sc.onActivity(a -> { a.editName.setText(NAME); a.spinnerDate.setSelection(1); });
            eventually(() -> { AtomicBoolean r=new AtomicBoolean(); sc.onActivity(a->r.set(a.spinnerTime.getCount()>1)); return r.get(); });
            sc.onActivity(a -> { a.spinnerTime.setSelection(1); a.buttonBooking.performClick(); });
            eventually(()->!prefs().getString("id","").isEmpty());
            String id=prefs().getString("id","");
            assertEquals("slot1",read(b(id)).getString("slotId")); assertEquals(NAME,read(b(id)).getString("name"));
            assertEquals(Boolean.TRUE,read(s("slot1")).getBoolean("isBooked"));
        }
        try (ActivityScenario<MyBookingActivity> sc=ActivityScenario.launch(MyBookingActivity.class)) {
            onView(withId(R.id.textRecords)).check(matches(withText(containsString(NAME))));
        }
    }
    @Test public void INT02_availableSlotsDisplayed() throws Exception {
        seedFree(); await(s("busy").set(slot(DATE,"15:00",true)));
        try (ActivityScenario<AvailableDatesActivity> sc=ActivityScenario.launch(AvailableDatesActivity.class)) {
            eventually(()->{ AtomicBoolean r=new AtomicBoolean(); sc.onActivity(a->{String t=((TextView)a.findViewById(R.id.textAvailableDates)).getText().toString();r.set(t.contains(DATE+" — "+TIME)&&!t.contains("15:00"));}); return r.get(); });
        }
    }
    @Test public void INT03_cancelBookingReleasesSlot() throws Exception {
        seedBooked(); seedPreferences();
        try (ActivityScenario<MyBookingActivity> sc=ActivityScenario.launch(MyBookingActivity.class)) {
            onView(withId(R.id.buttonCancel)).perform(click());
            eventually(()->prefs().getString("id","").isEmpty());
            assertFalse(read(b("booking1")).exists()); assertEquals(Boolean.FALSE,read(s("slot1")).getBoolean("isBooked"));
            onView(withId(R.id.textRecords)).check(matches(withText("У вас пока нет записей")));
        }
    }
    @Test public void INT04_adminAddsAndDeletesFreeTime() throws Exception {
        try (ActivityScenario<AdminActivity> sc=ActivityScenario.launch(AdminActivity.class)) {
            onView(withId(R.id.buttonAddTime)).perform(click());
            onView(withHint("Дата, например 2.11.2026")).perform(replaceText(DATE));
            onView(withHint("Время, например 7:00")).perform(replaceText(TIME),androidx.test.espresso.action.ViewActions.closeSoftKeyboard());
            onView(withText("Добавить")).perform(click());
            eventually(()->all("available_slots").size()==1);
            onView(withId(R.id.buttonDeleteTime)).perform(click());
            eventually(()-> { try { onView(withText(DATE+" — "+TIME)).check(matches(isDisplayed()));return true;}catch(Throwable e){return false;} });
            onView(withText(DATE+" — "+TIME)).perform(click());
            onView(withText("Удалить")).inRoot(isDialog()).perform(click());
            eventually(()->all("available_slots").isEmpty());
        }
    }
    @Test public void INT05_adminViewsAndDeletesBooking() throws Exception {
        seedBooked();
        try (ActivityScenario<AdminBookingsActivity> sc=ActivityScenario.launch(AdminBookingsActivity.class)) {
            eventually(()->{try{onView(withText(containsString(NAME))).check(matches(isDisplayed()));return true;}catch(Throwable e){return false;}});
            onView(withText("Удалить")).perform(click());
            onView(withText("Удалить")).inRoot(isDialog()).perform(click());
            eventually(()->!read(b("booking1")).exists());
            assertEquals(Boolean.FALSE,read(s("slot1")).getBoolean("isBooked"));
        }
    }
    // Functional UI tests complement the manually documented course scenarios.
    @Test public void UI01_emptyNameCannotEnter() {
        try(ActivityScenario<LoginActivity> sc=ActivityScenario.launch(LoginActivity.class)){
            sc.onActivity(a->{a.findViewById(R.id.buttonClient).performClick(); assertNotNull(((EditText)a.findViewById(R.id.editName)).getError());});
        }
    }
    @Test public void UI02_invalidNameCannotEnter() {
        try(ActivityScenario<LoginActivity> sc=ActivityScenario.launch(LoginActivity.class)){
            sc.onActivity(a->{((EditText)a.findViewById(R.id.editName)).setText("123");((EditText)a.findViewById(R.id.editPhone)).setText("89001234567");a.findViewById(R.id.buttonClient).performClick(); assertNotNull(((EditText)a.findViewById(R.id.editName)).getError());});
        }
    }
    @Test public void UI03_shortPhoneCannotEnter() {
        try(ActivityScenario<LoginActivity> sc=ActivityScenario.launch(LoginActivity.class)){
            sc.onActivity(a->{((EditText)a.findViewById(R.id.editName)).setText(NAME);((EditText)a.findViewById(R.id.editPhone)).setText("12345");a.findViewById(R.id.buttonClient).performClick(); assertNotNull(((EditText)a.findViewById(R.id.editPhone)).getError());});
        }
    }
    @Test public void UI04_wrongMasterPasswordRejected() {
        try(ActivityScenario<LoginActivity> sc=ActivityScenario.launch(LoginActivity.class)){
            sc.onActivity(a->{((EditText)a.findViewById(R.id.editPassword)).setText("invalid-test-password");a.findViewById(R.id.buttonAdmin).performClick(); assertNotNull(((EditText)a.findViewById(R.id.editPassword)).getError());});
        }
    }
    @Test public void UI05_clientEntersMenu() {
        try(ActivityScenario<LoginActivity> sc=ActivityScenario.launch(LoginActivity.class)){
            sc.onActivity(a->{((EditText)a.findViewById(R.id.editName)).setText(NAME);((EditText)a.findViewById(R.id.editPhone)).setText("89001234567");a.findViewById(R.id.buttonClient).performClick();});
            onView(withId(R.id.buttonManicure)).check(matches(isDisplayed())); onView(withId(R.id.buttonPedicure)).check(matches(isDisplayed())); pressBack();
        }
    }
    @Test public void UI06_masterEntersCabinet() {
        try(ActivityScenario<LoginActivity> sc=ActivityScenario.launch(LoginActivity.class)){
            sc.onActivity(a->{((EditText)a.findViewById(R.id.editPassword)).setText(BuildConfig.ADMIN_PASSWORD);a.findViewById(R.id.buttonAdmin).performClick();});
            onView(withId(R.id.buttonAddTime)).check(matches(isDisplayed())); pressBack();
        }
    }
    @Test public void UI07_noBookingsState() {
        try(ActivityScenario<MyBookingActivity> sc=ActivityScenario.launch(MyBookingActivity.class)){
            onView(withId(R.id.textRecords)).check(matches(withText("У вас пока нет записей")));
        }
    }
    @Test public void UI08_noSlotsState() throws Exception {
        try(ActivityScenario<AvailableDatesActivity> sc=ActivityScenario.launch(AvailableDatesActivity.class)){
            eventually(()->{ AtomicBoolean r=new AtomicBoolean();sc.onActivity(a->r.set(((TextView)a.findViewById(R.id.textAvailableDates)).getText().toString().contains("Пока нет свободных окон")));return r.get();});
        }
    }
}
