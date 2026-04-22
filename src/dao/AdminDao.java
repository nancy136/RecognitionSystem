package dao;

import model.Admin;
import java.sql.SQLException;

public class AdminDao extends BaseDao {

    public Admin selectAdmin(String name, String password) {
        Admin admin = null;
        try {
            String sql = "SELECT * FROM admin WHERE name = ? AND password = ?";
            pStatement = con.prepareStatement(sql);
            pStatement.setString(1, name);
            pStatement.setString(2, password);
            rs = pStatement.executeQuery();
            
            if (rs.next()) {
                admin = new Admin();
                admin.setId(rs.getInt("id"));          
                admin.setName(rs.getString("name"));
                admin.setPassword(rs.getString("password"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            close();
        }
        return admin;
    }
    
    /**
     * 检查并注册（在一个连接中完成）
     * @return -1:用户名已存在, 1:注册成功, 0:注册失败
     */
    public int checkAndRegister(String name, String password) {
        try {
            // 1. 检查用户名是否已存在
            String checkSql = "SELECT COUNT(*) FROM admin WHERE name = ?";
            pStatement = con.prepareStatement(checkSql);
            pStatement.setString(1, name);
            rs = pStatement.executeQuery();
            
            if (rs.next() && rs.getInt(1) > 0) {
                return -1; // 用户名已存在
            }
            
            // 关闭前面的资源
            if (rs != null) rs.close();
            if (pStatement != null) pStatement.close();
            
            // 2. 执行注册
            String insertSql = "INSERT INTO admin (name, password) VALUES (?, ?)";
            pStatement = con.prepareStatement(insertSql);
            pStatement.setString(1, name);
            pStatement.setString(2, password);
            
            int result = pStatement.executeUpdate();
            return result > 0 ? 1 : 0; // 1成功，0失败
            
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        } finally {
            close(); // 最后关闭连接
        }
    }
    
    // 下面的旧方法可以保留，但建议不再使用
    // 如果其他地方有调用，需要改为调用 checkAndRegister
    public boolean isUsernameExist(String name) {
        try {
            String sql = "SELECT COUNT(*) FROM admin WHERE name = ?";
            pStatement = con.prepareStatement(sql);
            pStatement.setString(1, name);
            rs = pStatement.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            close();
        }
        return false;
    }
    
    public boolean register(String name, String password) {
        try {
            String sql = "INSERT INTO admin (name, password) VALUES (?, ?)";
            pStatement = con.prepareStatement(sql);
            pStatement.setString(1, name);
            pStatement.setString(2, password);
            
            int result = pStatement.executeUpdate();
            return result > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            close();
        }
    }
}