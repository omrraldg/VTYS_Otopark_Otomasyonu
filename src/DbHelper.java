import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;

public class DbHelper {
   
    private final String url = "jdbc:postgresql://localhost:5432/OtoparkDB";
    private final String user = "postgres";
    
    
    private static String password = null; 

    public Connection getConnection() throws SQLException {
      
        if (password == null) {
           
            JPasswordField pf = new JPasswordField();
            int okCxl = JOptionPane.showConfirmDialog(null, pf, "Lütfen Veritabanı Şifrenizi Girin:", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (okCxl == JOptionPane.OK_OPTION) {
                password = new String(pf.getPassword());
            } else {
               
                throw new SQLException("Şifre girilmediği için bağlantı kurulamadı.");
            }
        }
        
        return DriverManager.getConnection(url, user, password);
    }

    public void showErrorMessage(SQLException exception) {
        
        JOptionPane.showMessageDialog(null, "Veritabanı Hatası: " + exception.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
    }
}