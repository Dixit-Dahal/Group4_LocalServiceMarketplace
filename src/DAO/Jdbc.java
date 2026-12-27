package DAO;

import Database.MySqlConnection;
import java.sql.*;

/** The caller owns the connection and controls the transaction. */
final class Jdbc {
    private Jdbc() {}
    static Connection open() throws SQLException {
        var db=new MySqlConnection().openConnection();
        if(db==null) throw new SQLException("Connection unavailable");
        return db;
    }
    static void check(boolean valid,String error){if(!valid) throw new IllegalArgumentException(error);}
    static PreparedStatement bind(Connection db,String sql,Object... values) throws SQLException {
        var p=db.prepareStatement(sql);
        try {
            for(int i=0;i<values.length;i++) p.setObject(i+1,values[i]);
        } catch(SQLException | RuntimeException failure) {
            try { p.close(); } catch(SQLException suppressed) { failure.addSuppressed(suppressed); }
            throw failure;
        }
        return p;
    }
    static int update(Connection db,String sql,Object... values) throws SQLException {
        try(var p=bind(db,sql,values)){return p.executeUpdate();}
    }
}
