package model;

import java.io.Serializable;
//用户类
public class User implements Serializable {
    private String name;
    public String getName(){
        return name;
    }
    public void setName(String s){
        this.name = s;
    }
}
