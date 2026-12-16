import com.example.beatysalon.BookingsUtils;
import com.example.beatysalon.data.*;
import java.util.*;
public class DomainSmoke {
 static int n=0;
 static void check(boolean b,String name){if(!b)throw new AssertionError(name);n++;System.out.println("PASS: "+name);}
 public static void main(String[] args){
  check(!BookingsUtils.isDateValid("31.02.2026"),"invalid date");
  check(BookingsUtils.isDateValid("29.02.2028"),"leap date");
  check(BookingsUtils.normalizeDate("5.1.26").equals("05.01.2026"),"date normalization");
  check(BookingsUtils.normalizeTime("9:5").equals("09:05"),"time normalization");
  check(!BookingsUtils.isTimeValid("24:00"),"time range");
  check(BookingsUtils.isNameValid("Анна-Мария")&&!BookingsUtils.isNameValid("Анна123"),"name validation");
  check(BookingsUtils.isPhoneValid("+79991234567")&&!BookingsUtils.isPhoneValid("abc123"),"phone validation");
  TimeSlot a=new TimeSlot("1","30.12.2026","18:00",false),b=new TimeSlot("2","01.01.2027","09:00",false);
  check(BookingRules.sortSlots(Arrays.asList(b,a)).get(0)==a,"cross-year sorting");
  BookingRecord x=new BookingRecord("a","Мария","manicure","Маникюр","30.12.2026","10:00","s1"),
                y=new BookingRecord("b","Анна","pedicure","Педикюр","01.01.2027","9:00","s2");
  List<BookingRecord> rows=Arrays.asList(y,x);
  check(BookingRules.filter(rows,"мария","",false).equals(Arrays.asList(x)),"case-insensitive search");
  check(BookingRules.filter(rows,"","Педикюр",true).equals(Arrays.asList(y)),"service filter");
  check(BookingRules.filter(rows,"","",false).get(0)==x,"booking sort");
  check(BookingRules.countByService(rows).get("Маникюр")==1,"service aggregation");
  System.out.println(n+" checks passed");
 }
}
