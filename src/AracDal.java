import java.sql.*;
import java.util.ArrayList;

public class AracDal {
    
    public ArrayList<Arac> getAll() throws SQLException {
        Connection connection = null;
        DbHelper dbHelper = new DbHelper();
        Statement statement = null;
        ResultSet resultSet;
        ArrayList<Arac> araclar = new ArrayList<>();

        try {
            connection = dbHelper.getConnection();
            statement = connection.createStatement();
            
            String sql = "SELECT a.*, m.\"modelAdi\", t.\"tipAdi\" " +
                         "FROM \"Araclar\" a " +
                         "LEFT JOIN \"Modeller\" m ON a.\"modelID\" = m.\"modelID\" " +
                         "LEFT JOIN \"AracTipleri\" t ON a.\"tipID\" = t.\"tipID\" " +
                         "ORDER BY a.\"aracID\" ASC";
            
            resultSet = statement.executeQuery(sql);
            
            while (resultSet.next()) {
                araclar.add(new Arac(
                    resultSet.getInt("aracID"),
                    resultSet.getString("plaka"),
                    resultSet.getString("renk"),
                    resultSet.getInt("yil"),
                    resultSet.getInt("musteriID"),
                    resultSet.getInt("modelID"),
                    resultSet.getString("modelAdi"), 
                    resultSet.getInt("tipID"),
                    resultSet.getString("tipAdi")    
                ));
            }
        } catch (SQLException exception) {
            dbHelper.showErrorMessage(exception);
        } finally {
            if(statement != null) statement.close();
            if(connection != null) connection.close();
        }
        return araclar;
    }

    public ArrayList<String[]> getIceridekiAraclar() {
        ArrayList<String[]> liste = new ArrayList<>();
        Connection connection = null;
        DbHelper dbHelper = new DbHelper();
        Statement statement = null;
        ResultSet rs = null;

        try {
            connection = dbHelper.getConnection();
            statement = connection.createStatement();

            String sql = "SELECT a.\"plaka\", p.\"yerKodu\", g.\"girisSaati\", t.\"ucret\" " +
                         "FROM \"GirisCikisIslemleri\" g " +
                         "JOIN \"Araclar\" a ON g.\"aracID\" = a.\"aracID\" " +
                         "JOIN \"ParkYerleri\" p ON g.\"parkYeriID\" = p.\"parkYeriID\" " +
                         "LEFT JOIN \"Tarifeler\" t ON a.\"tipID\" = t.\"tipID\" " + 
                         "WHERE g.\"cikisSaati\" IS NULL " +
                         "ORDER BY g.\"girisSaati\" DESC";

            rs = statement.executeQuery(sql);

            while (rs.next()) {
                String plaka = rs.getString("plaka");
                String yer = rs.getString("yerKodu");
                Timestamp giris = rs.getTimestamp("girisSaati");
                
                double tarifeUcret = rs.getObject("ucret") != null ? rs.getDouble("ucret") : 50.0;

                long farkMs = System.currentTimeMillis() - giris.getTime();
                double saat = (double) farkMs / (1000 * 60 * 60);
                if (saat < 1) saat = 1; 
                
                double toplamBorc = Math.round(saat * tarifeUcret * 100.0) / 100.0;

                liste.add(new String[]{ plaka, yer, giris.toString(), String.valueOf(toplamBorc) + " TL" });
            }
        } catch (Exception e) {
            e.printStackTrace(); 
        } finally {
            try {
                if(rs!=null) rs.close();
                if(statement!=null) statement.close();
                if(connection!=null) connection.close();
            } catch(SQLException ex){}
        }
        return liste;
    }

    public void aracEkle(String plaka, int modelID, int tipID, int parkYeriID, int musteriID, String renk, int yil) throws SQLException {
        Connection connection = null;
        DbHelper dbHelper = new DbHelper();
        PreparedStatement statement = null;
        try {
            connection = dbHelper.getConnection();
            String sql = "CALL \"sp_AracGiris\"(?, ?, ?, ?, ?, ?, ?)";
            statement = connection.prepareStatement(sql);
            
            statement.setString(1, plaka);
            statement.setInt(2, modelID);
            statement.setInt(3, tipID);
            statement.setInt(4, parkYeriID);
            if (musteriID == 0) statement.setNull(5, Types.INTEGER);
            else statement.setInt(5, musteriID);
            statement.setString(6, renk);
            statement.setInt(7, yil);
            
            statement.execute();
        } catch (SQLException exception) {
            dbHelper.showErrorMessage(exception);
            throw exception;
        } finally {
            if(statement != null) statement.close();
            if(connection != null) connection.close();
        }
    }

    public void aracCikis(String plaka) throws SQLException {
        Connection connection = null;
        DbHelper dbHelper = new DbHelper();
        PreparedStatement statement = null;
        try {
            connection = dbHelper.getConnection();
            String sql = "CALL \"sp_AracCikis\"(?)";
            statement = connection.prepareStatement(sql);
            statement.setString(1, plaka);
            statement.execute();
        } catch (SQLException exception) {
            dbHelper.showErrorMessage(exception);
            throw exception; 
        } finally {
            if(statement != null) statement.close();
            if(connection != null) connection.close();
        }
    }
    
    public void aracSil(int aracID) throws SQLException {
        Connection connection = null;
        DbHelper dbHelper = new DbHelper();
        PreparedStatement psSil = null;
        try {
            connection = dbHelper.getConnection();
            String silSql = "DELETE FROM \"Araclar\" WHERE \"aracID\" = ?";
            psSil = connection.prepareStatement(silSql);
            psSil.setInt(1, aracID);
            psSil.executeUpdate();
        } catch (SQLException exception) {
            dbHelper.showErrorMessage(exception);
        } finally {
            if(psSil != null) psSil.close();
            if(connection != null) connection.close();
        }
    }

    public boolean plakaVarMi(String plaka) throws SQLException {
        boolean sonuc = false;
        Connection connection = new DbHelper().getConnection();
        String arananPlaka = plaka.replace(" ", "").toUpperCase();
        String sql = "SELECT count(*) FROM \"Araclar\" WHERE \"plaka\" = ?";
        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setString(1, arananPlaka);
        ResultSet rs = statement.executeQuery();
        if(rs.next()) { if(rs.getInt(1) > 0) sonuc = true; }
        connection.close();
        return sonuc;
    }

    public ArrayList<ComboBoxItem> getMusteriListesi() throws SQLException {
        ArrayList<ComboBoxItem> list = new ArrayList<>();
        Connection connection = new DbHelper().getConnection();
        Statement statement = connection.createStatement();
        String sql = "SELECT m.\"musteriID\", k.\"ad\", k.\"soyad\" FROM \"Musteriler\" m JOIN \"Kisiler\" k ON m.\"musteriID\" = k.\"kisiID\"";
        ResultSet rs = statement.executeQuery(sql);
        while(rs.next()){ 
            list.add(new ComboBoxItem(rs.getInt("musteriID"), rs.getString("ad") + " " + rs.getString("soyad"))); 
        }
        connection.close();
        return list;
    }

    public ArrayList<ComboBoxItem> getModeller() throws SQLException {
        ArrayList<ComboBoxItem> list = new ArrayList<>();
        Connection connection = new DbHelper().getConnection();
        Statement statement = connection.createStatement();
        ResultSet rs = statement.executeQuery("SELECT \"modelID\", \"modelAdi\" FROM \"Modeller\"");
        while(rs.next()){ list.add(new ComboBoxItem(rs.getInt("modelID"), rs.getString("modelAdi"))); }
        connection.close();
        return list;
    }
    
    public void modelEkle(String modelAdi) throws SQLException {
        Connection connection = new DbHelper().getConnection();
        String sql = "INSERT INTO \"Modeller\" (\"markaID\", \"modelAdi\") VALUES (1, ?)";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, modelAdi);
        ps.executeUpdate();
        connection.close();
    }

    public ArrayList<ComboBoxItem> getTipler() throws SQLException {
        ArrayList<ComboBoxItem> list = new ArrayList<>();
        Connection connection = new DbHelper().getConnection();
        Statement statement = connection.createStatement();
        ResultSet rs = statement.executeQuery("SELECT \"tipID\", \"tipAdi\" FROM \"AracTipleri\"");
        while(rs.next()){ list.add(new ComboBoxItem(rs.getInt("tipID"), rs.getString("tipAdi"))); }
        connection.close();
        return list;
    }

    public ArrayList<ComboBoxItem> getBosParkYerleri() throws SQLException {
        ArrayList<ComboBoxItem> list = new ArrayList<>();
        Connection connection = new DbHelper().getConnection();
        Statement statement = connection.createStatement();
        ResultSet rs = statement.executeQuery("SELECT \"parkYeriID\", \"yerKodu\" FROM \"ParkYerleri\" WHERE \"durum\" = 'Bos' ORDER BY \"yerKodu\" ASC");
        while(rs.next()){ list.add(new ComboBoxItem(rs.getInt("parkYeriID"), rs.getString("yerKodu"))); }
        connection.close();
        return list;
    }
}