package com.example.garagemoto.Model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.example.garagemoto.View.ViewTableGarage;
import com.example.garagemoto.View.ViewTableManager;
import com.example.garagemoto.View.ViewTableMessage;
import com.example.garagemoto.View.ViewTablePieces;
import com.example.garagemoto.View.ViewTableRdv;
import com.example.garagemoto.View.ViewTableUser;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class BD{

    // static ObservableList<ViewTableManager> Displayable = FXCollections.observableArrayList();
    static ViewTablePieces pieceObject;
    static ViewTableUser userlist;
 


    Connection conn = null;

    /**
     * Construit l'URL JDBC à partir des variables d'environnement (ou propriétés système).
     * Variables supportées :
     *   DB_HOST     – hôte MySQL          (défaut : localhost)
     *   DB_PORT     – port MySQL           (défaut : 3306)
     *   DB_NAME     – nom de la base       (défaut : moto)
     *   DB_USER     – utilisateur MySQL    (défaut : root)
     *   DB_PASSWORD – mot de passe MySQL   (défaut : root)
     */
    public static Connection DbConnection(){

        String host     = getEnv("DB_HOST",     "localhost");
        String port     = getEnv("DB_PORT",     "3306");
        String dbName   = getEnv("DB_NAME",     "moto");
        String user     = getEnv("DB_USER",     "root");
        String password = getEnv("DB_PASSWORD", "root");

        String url = "jdbc:mysql://" + host + ":" + port + "/" + dbName
                   + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Europe/Paris";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(url, user, password);
            return conn;

        } catch (Exception exception) {
            throw new RuntimeException(
                "Impossible de se connecter à la base de données (" + url + ")", exception
            );
        }
    }

    /**
     * Lit d'abord les propriétés système (-D), puis les variables d'environnement,
     * et retourne la valeur par défaut si aucune n'est définie.
     */
    private static String getEnv(String key, String defaultValue) {
        String sysProp = System.getProperty(key);
        if (sysProp != null && !sysProp.isEmpty()) return sysProp;
        String envVar = System.getenv(key);
        if (envVar != null && !envVar.isEmpty()) return envVar;
        return defaultValue;
    }


    public void addRDVRequest(String motif, String comment, Integer pieceId){
        String query = "INSERT INTO rdv(motif, comment, id_piece) VALUES (?, ?, ?)";
        try (Connection conn = DbConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, motif);
            stmt.setString(2, comment);
            setNullableInt(stmt, 3, pieceId);
            stmt.executeUpdate();
        } catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    public void updateRDVRequest(int requestId, String motif, String comment, Integer pieceId){
        String query = "UPDATE rdv SET motif = ?, comment = ?, id_piece = ? WHERE id_rdv = ?";
        try (Connection conn = DbConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, motif);
            stmt.setString(2, comment);
            setNullableInt(stmt, 3, pieceId);
            stmt.setInt(4, requestId);
            stmt.executeUpdate();
        } catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    public void delateRequest(int taskId){
        String query = "DELETE FROM rdv WHERE id_rdv = ?";
        try (Connection conn = DbConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, taskId);
            stmt.executeUpdate();
        } catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    private static void setNullableInt(PreparedStatement stmt, int index, Integer value) throws SQLException {
        if (value == null || value == 0) {
            stmt.setNull(index, java.sql.Types.INTEGER);
        } else {
            stmt.setInt(index, value);
        }
    }



    
    //Message Database Request
    public void getMessageRequests(){
        Connection conn = DbConnection();
        PreparedStatement pr_stmt = null;
        ResultSet rs = null;

        // ObservableList<ViewTableMessage> list = FXCollections.observableArrayList();

        try{
            String query = 
            "SELECT * FROM message";
            pr_stmt = conn.prepareStatement(query);
            rs = pr_stmt.executeQuery();
            while (rs.next()) {
                Integer id_message = rs.getInt("id_message");
                String mess_Garage = rs.getString("messageGarage");
                String mess_User = rs.getString("messageUser");
                
                new ViewTableMessage(
                    id_message, 
                    mess_Garage, 
                    mess_User
                    );

                System.out.println(
                    "id    :" + id_message + "  Message Garagiste  :" + mess_Garage + "  Message User  :" + mess_User
                );
            }
            conn.close();
            pr_stmt.close();

        }catch (SQLException e){
            throw  new RuntimeException(e);
        }
    }


    public ObservableList<ViewTablePieces> getPiecesRequests(){
        ObservableList<ViewTablePieces> pieces = FXCollections.observableArrayList();
        String query = "SELECT * FROM pieces";
        try (Connection conn = DbConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                pieces.add(new ViewTablePieces(
                    rs.getInt("id_piece"),
                    rs.getString("nom_piece"),
                    rs.getInt("type_piece"),
                    rs.getInt("prix_piece")
                ));
            }
        } catch (SQLException e){
            throw new RuntimeException(e);
        }
        return pieces;
    }

    //User Database Request
    public static ViewTableUser getUserRequests(){
        Connection conn = DbConnection();
        Statement pr_stmt = null;
        ResultSet rs = null;



        try{
            String query = 
            "SELECT * FROM user";
            pr_stmt = conn.createStatement();
            rs = pr_stmt.executeQuery(query);


            while (rs.next()) {
                Integer id_user = rs.getInt("id_user");
                String UserName = rs.getString("NomUser");
                String UserEmail = rs.getString("Email");
                String UserAdresse = rs.getString("adresse");
                Integer TellNum = rs.getInt("num_telephone");

                userlist = new ViewTableUser(
                    id_user, 
                    UserName, 
                    UserEmail, 
                    UserAdresse,
                    TellNum
                );


                System.out.println(
                    "id    :" + id_user 
                    + "  Nom utilisateur  :" 
                    + UserName + "  mail utilisateur : " 
                    + UserEmail + "  adresse utilisateur : " 
                    + UserAdresse + " téléphone utilisateur " 
                    + TellNum + " ."
                );
            }
            conn.close();
            pr_stmt.close();

        }catch (SQLException e){
            throw new RuntimeException(e);
        }

        return userlist;
    }

    //Garage Database Request
    public void getGarageRequests(){
        Connection conn = DbConnection();
        PreparedStatement pr_stmt = null;
        ResultSet rs = null;

        try{
            String query = 
            "SELECT * FROM garage";
            pr_stmt = conn.prepareStatement(query);
            rs = pr_stmt.executeQuery();
            while (rs.next()) {
                Integer id_garage = rs.getInt("id_garage");
                String GarageName = rs.getString("NomGarage");
                String GarageAdresse = rs.getString("Adresse");
                String GarageEmail = rs.getString("Email");

                new ViewTableGarage(
                    id_garage, 
                    GarageName, 
                    GarageAdresse, 
                    GarageEmail
                );

                System.out.println(
                    "id    :" + id_garage 
                    + "  Nom du garagiste  :" 
                    + GarageName + "  mail du garagiste : " 
                    + GarageAdresse + "  adresse du garagiste : " 
                    + GarageEmail + " téléphone du garagiste " 
                    + " ."
                );
            }
            conn.close();
            pr_stmt.close();

        }catch (SQLException e){
            throw  new RuntimeException(e);
        }

    }


    //RDV Database Request
    public static ObservableList<ViewTableRdv> getRdvRequests(){
        Connection conn = DbConnection();
        Statement pr_stmt = null;
        ResultSet rs = null;

        ObservableList<ViewTableRdv> list = FXCollections.observableArrayList();


        
        try{
            // list.clear();
            
            String query = 
            "SELECT * FROM rdv";
            pr_stmt = conn.createStatement();
            rs = pr_stmt.executeQuery(query);

            list.clear();

            ViewTableRdv rdvlist;
            while (rs.next()){
                Integer requestId = rs.getInt("id_rdv");
                String  requestComment = rs.getString("comment");
                String requestMotif = rs.getString("motif");
        
                rdvlist = new ViewTableRdv(
                    requestId,
                    requestMotif,                      
                    requestComment
                );

                list.add( rdvlist );
    
                System.out.println(
                    "id    :" + requestId 
                    + "  commentaire  :" + requestComment
                    + "  motif : " + requestMotif
                    +  " ."
                );
        }
            conn.close();
            pr_stmt.close();
            
        }catch (SQLException e){
            throw new RuntimeException(e);
        }
        
        return list;
    }

    public static ObservableList<ViewTableManager> getAllRequest(){
    Connection conn = DbConnection();
    PreparedStatement pr_stmt = null;
    ResultSet rs = null;

    // Creation of table Manager list
    //keep data from different tables but of the same Class type
    ObservableList<ViewTableManager> list = FXCollections.observableArrayList();

        try{
            String query =
            "SELECT r.id_rdv, r.motif, r.comment, r.id_piece, " +
            "u.NomUser, u.Email, u.adresse, u.num_telephone, " +
            "p.nom_piece, p.prix_piece, p.type_piece, " +
            "m.messageGarage, m.messageUser " +
            "FROM rdv r " +
            "LEFT JOIN garage g ON r.id_garage = g.id_garage " +
            "LEFT JOIN message m ON r.id_message = m.id_message " +
            "LEFT JOIN pieces p ON r.id_piece = p.id_piece " +
            "LEFT JOIN user u ON r.id_user = u.id_user";
            pr_stmt = conn.prepareStatement(query);
            rs = pr_stmt.executeQuery();

            ViewTableManager managerlist;
            while (rs.next()) {

                managerlist = new ViewTableManager(
                    rs.getInt("id_rdv"),
                    rs.getString("motif"),
                    rs.getString("comment"),

                    rs.getString("NomUser"),
                    rs.getString("Email"),
                    rs.getString("adresse"),
                    rs.getInt("num_telephone"),

                    rs.getInt("id_piece"),
                    rs.getString("nom_piece"),
                    rs.getInt("type_piece"),
                    rs.getInt("prix_piece"),

                    rs.getString("messageGarage"),
                    rs.getString("messageUser")
                );

                list.add(managerlist);

            }
            conn.close();
            pr_stmt.close();
            //After request close all access to database

        }catch (SQLException e){
            throw  new RuntimeException(e);
        }
        return list;
    }

}

