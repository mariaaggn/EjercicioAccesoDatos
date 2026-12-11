package org.example.data;

import com.mysql.cj.jdbc.MysqlDataSource;

import javax.sql.DataSource;

/**
 * Crea un único DataSource para conectarse a la base de datos.
 * Las credenciales se leen de las variables de entorno USER y PASSWORD.
 */
public class DataSourceFactory {
    private static String url = "jdbc:mysql://localhost:3307/ad";
    private static String username = System.getenv("USER");
    private static String password = System.getenv("PASSWORD");
    private static DataSource dataSource = null;

    public static DataSource getDataSource() {
        if(dataSource == null) {
            if(username == null || password == null) {
                throw new RuntimeException("Username and/or password are mandatory");
            }
            MysqlDataSource ds = new MysqlDataSource();
            ds.setURL(url);
            ds.setUser(username);
            ds.setPassword(password);
            dataSource = ds;
        }
        return dataSource;
    }
}
