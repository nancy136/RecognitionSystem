package util;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

public class ReadProperties {

	private static ReadProperties rp;
	
	public String dbUtil;
	public String dbUserName;
	public String dbPassword;
	
	private ReadProperties() {
		loadProperties();
	}
	
	public static ReadProperties initial() {
		if(rp==null) 
			rp=new ReadProperties();
		return rp;
	}
	
	private void loadProperties() {
		InputStream ips=getClass().getResourceAsStream("/db.properties");
		Properties properties=new Properties();
		
		try {
			properties.load(ips);
			this.dbUtil=properties.getProperty("dburl");
			this.dbUserName=properties.getProperty("username");
			this.dbPassword=properties.getProperty("password");
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
		}
		
	}
}
