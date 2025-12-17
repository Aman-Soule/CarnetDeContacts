package config;

public class Constants {
    public static String HOST = "localhost";
    public static int PORT = 3306;
    public static String USER = "root";
    public static String PASSWORD = "P@asser123";
    public static String DATABASE = "carnetcontacts";
    public static String URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE;
    public static String DRIVER = "com.mysql.cj.jdbc.Driver";
}
