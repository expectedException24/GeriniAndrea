package com.gerini;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class Main {
public static void main(String[] args) throws Exception {
        ServerSocket server = new ServerSocket(3000);

        
        do {
            Socket u = server.accept();
            BufferedReader in = new BufferedReader(new InputStreamReader(u.getInputStream()));
            PrintWriter out = new PrintWriter(u.getOutputStream(), true);
            Service s=new Service(u);
            s.start();
        } while(true);
    }
}