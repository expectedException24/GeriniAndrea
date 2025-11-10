package com.gerini;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;

public class Service extends Thread {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private ArrayList<Account> accounts = new ArrayList<>();
    private ArrayList<Msg> messages = new ArrayList<>();
    private String name;
    private int ID = 0;

    public Service(Socket socket) throws IOException {
        this.socket = socket;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(socket.getOutputStream(), true);
        Account a = new Account("admin", "1234");
        Account a2 = new Account("admin1", "1234");
        accounts.add(a);
        accounts.add(a2);
    }

    public void run() {
        out.println("WELCOME");
        try {

            while (true) {
                String linea = in.readLine(); // esempio di input: "ADD Ciao a tutti"
                String[] cmds = linea.split(" ", 2); // parti[0] = "ADD", parti[1] = "Ciao a tutti"
                if (cmds[0] == null)
                    break;

                switch (cmds[0]) {
                    case "ADD":
                        if (name == null) {
                            out.println("ERR LOGINREQUIRED");
                            break;
                        }
                        add(cmds[1]);
                        break;
                    case "LIST":
                        if (name == null) {
                            out.println("ERR LOGINREQUIRED");
                            break;
                        }
                        show();
                        break;
                    case "DEL":
                        if (name == null) {
                            out.println("ERR LOGINREQUIRED");
                            break;
                        }
                        remove(cmds[1]);
                        break;
                    case "QUIT":
                        out.println("BYE");
                        socket.close();
                        break;
                    case "LOGIN":
                        while (!login(cmds[1])) {
                            out.println("ERR");
                        }
                        break;
                    default:
                        out.println("ERR UNKNOWNCMD");
                        break;
                }
            }
        } catch (Exception e) {
            // TODO: handle exception
        }
    }

    private synchronized void add(String msg) throws IOException {
        if (msg != null) {
            Msg m = new Msg(ID, name, msg);
            messages.add(m);
            out.println("OK ADDED" + ID);
            ID++;

        } else {
            out.println("ERR SYNTAX");

        }
    }

    private synchronized void remove(String sId) {
        int id;
        if(sId == null||sId==""){
            out.println("ERR SYNTAX");
        }else{
            try {
                id = Integer.parseInt(sId);
                if (messages.get(id).removeElement(name)) {
                    out.println("OK DELETED");
                    ID--;
                }else{
                    out.println("ERR PERMISSION");
                }
            } catch (NumberFormatException ex) {
                out.println("ERR NOTFOUND");
    
            }
        }
        

    }

    private void show() {
        out.println("BOARD:");
        for (Msg message : messages) {
            out.println(message.toString());
        }
        out.println("END");
    }

    private boolean login(String name) throws IOException {
        if(name == null||name==""){
            out.println("ERR SYNTAX");
            return false;
        }else{
            Account login = new Account(name, "1234");
            for (Account account : accounts) {
                if (account.equals(login)) {
                    out.println("OK");
                    this.name = name;
                    return true;
                }
            }
            return false;
        }

    }

}
