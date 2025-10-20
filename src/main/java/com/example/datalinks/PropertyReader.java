package com.example.datalinks;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PropertyReader {
    private Properties appProps = null;
    private static PropertyReader propertyReader = null;

    private  PropertyReader() {
        try {

            appProps = new Properties();
            String currentDir = System.getProperty("user.dir");
            System.out.println("currentDir=="+currentDir);
            appProps.load(new FileInputStream(currentDir + "/AppSetting.properties"));
        } catch (FileNotFoundException ex) {
            Logger.getLogger(PropertyReader.class.getName()).log(Level.SEVERE, null, ex);
        } catch (IOException ex) {
            Logger.getLogger(PropertyReader.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public static PropertyReader getCurrentInstance(){
        if(propertyReader==null){
            propertyReader=new PropertyReader();
        }
        return propertyReader;
    }

    public void setAppProperty(String key, String value) {
        appProps.setProperty(key, value);
    }

    public String getAppProperty(String key) {
        return appProps.getProperty(key)
                ;
    }
}
