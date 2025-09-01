package com.mycompany.httpserver1;

public class microSpringBoot {
    public static void main(String[] args) {
        try {
            Httpserverasync httpserverasync = new Httpserverasync(35000);
            Httpserverasync.loadComponents(args);
            httpserverasync.start();
        }catch (Exception e){
            e.printStackTrace();
        }

    }
}
