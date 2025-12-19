import java.sql.*;
import java.util.ArrayList;

public class MusteriDal {

    public ArrayList<Musteri> getAll() throws SQLException {
        ArrayList<Musteri> musteriler = new ArrayList<>();
        Connection connection = null;
        DbHelper dbHelper = new DbHelper();
        Statement statement = null;
        ResultSet rs = null;

        try {
            connection = dbHelper.getConnection();
            statement = connection.createStatement();
            
            String sql = "SELECT k.*, m.\"adres\", m.\"musteriTipi\", m.\"uyelikTarihi\" " +
                         "FROM \"Musteriler\" m " +
                         "JOIN \"Kisiler\" k ON m.\"musteriID\" = k.\"kisiID\" " +
                         "ORDER BY k.\"ad\" ASC"; 
            
            rs = statement.executeQuery(sql);
            
            while(rs.next()) {
                musteriler.add(new Musteri(
                    rs.getInt("kisiID"),       
                    rs.getString("ad"),
                    rs.getString("soyad"),
                    rs.getString("telefon"),
                    rs.getString("email"),
                    rs.getString("adres"), 
                    rs.getString("musteriTipi"),
                    rs.getDate("uyelikTarihi") 
                ));
            }
        } catch (SQLException exception) {
            dbHelper.showErrorMessage(exception);
        } finally {
            if (rs != null) rs.close();
            if (statement != null) statement.close();
            if (connection != null) connection.close();
        }
        return musteriler;
    }

    public void ekle(String ad, String soyad, String tel, String email, String tip) throws SQLException {
        Connection connection = null;
        DbHelper dbHelper = new DbHelper();
        PreparedStatement statement = null;

        try {
            connection = dbHelper.getConnection();
            
            String sql = "CALL \"sp_MusteriEkle\"(?, ?, ?, ?, ?)";
            
            statement = connection.prepareStatement(sql);
            statement.setString(1, ad);
            statement.setString(2, soyad);
            statement.setString(3, tel);
            statement.setString(4, email);
            statement.setString(5, tip);
            
            statement.execute();
            
        } catch (SQLException exception) {
            dbHelper.showErrorMessage(exception);
        } finally {
            if (statement != null) statement.close();
            if (connection != null) connection.close();
        }
    }

    public void guncelle(Musteri musteri) throws SQLException {
        Connection connection = null;
        DbHelper dbHelper = new DbHelper();
        PreparedStatement psKisi = null;
        PreparedStatement psMusteri = null;

        try {
            connection = dbHelper.getConnection();
            connection.setAutoCommit(false);

            String sqlKisi = "UPDATE \"Kisiler\" SET \"ad\"=?, \"soyad\"=?, \"telefon\"=?, \"email\"=? WHERE \"kisiID\"=?";
            psKisi = connection.prepareStatement(sqlKisi);
            psKisi.setString(1, musteri.getAd());
            psKisi.setString(2, musteri.getSoyad());
            psKisi.setString(3, musteri.getTelefon());
            psKisi.setString(4, musteri.getEmail());
            psKisi.setInt(5, musteri.getKisiID());
            psKisi.executeUpdate();

            String sqlMusteri = "UPDATE \"Musteriler\" SET \"adres\"=?, \"musteriTipi\"=? WHERE \"musteriID\"=?";
            psMusteri = connection.prepareStatement(sqlMusteri);
            psMusteri.setString(1, musteri.getAdres());
            psMusteri.setString(2, musteri.getMusteriTipi());
            psMusteri.setInt(3, musteri.getKisiID());
            psMusteri.executeUpdate();
            connection.commit();

        } catch (SQLException exception) {
           
            if (connection != null) {
                try {
                    connection.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            dbHelper.showErrorMessage(exception);
        } finally {
            if (psKisi != null) psKisi.close();
            if (psMusteri != null) psMusteri.close();
            if (connection != null) connection.close();
        }
    }

    public void sil(int id) throws SQLException {
        Connection connection = null;
        DbHelper dbHelper = new DbHelper();
        PreparedStatement ps = null;

        try {
            connection = dbHelper.getConnection();
            String sql = "DELETE FROM \"Kisiler\" WHERE \"kisiID\"=?";
            ps = connection.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException exception) {
            dbHelper.showErrorMessage(exception);
        } finally {
            if (ps != null) ps.close();
            if (connection != null) connection.close();
        }
    }
}