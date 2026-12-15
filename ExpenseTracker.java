import java.sql.*;
import java.math.BigDecimal;
public class ExpenseTracker {
 public static void main(String[] a) throws Exception {
  try(Connection c=DriverManager.getConnection("jdbc:sqlite:expenses.db")){
   try(Statement s=c.createStatement()){s.executeUpdate("CREATE TABLE IF NOT EXISTS expenses(id INTEGER PRIMARY KEY, category TEXT NOT NULL, cents INTEGER NOT NULL CHECK(cents>0))");}
   if(a.length==3 && a[0].equals("add")){
    long cents=new BigDecimal(a[2]).movePointRight(2).longValueExact();
    if(cents<=0 || a[1].isBlank()) throw new IllegalArgumentException("Positive amount and category required");
    try(PreparedStatement p=c.prepareStatement("INSERT INTO expenses(category,cents) VALUES(?,?)")){p.setString(1,a[1]);p.setLong(2,cents);p.executeUpdate();}
   } else if(a.length==0 || (a.length==1 && a[0].equals("summary"))){
    try(Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT category,SUM(cents) FROM expenses GROUP BY category ORDER BY category")){while(r.next())System.out.println(r.getString(1)+": "+BigDecimal.valueOf(r.getLong(2),2));}
   } else System.out.println("Usage: add Food 125.50 | summary");
  }
 }
}
