package dao;

import java.sql.*;

import util.DbUtil;

public abstract class BaseDao {
	
	protected Connection con=DbUtil.getConnection();
	protected PreparedStatement pStatement=null;
	protected ResultSet rs=null;
	
	// 完善资源关闭方法：关闭所有数据库资源
	protected void close() {
		try {
			if(rs != null) rs.close();
			if(pStatement != null) pStatement.close();
			if(con != null) con.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
}
