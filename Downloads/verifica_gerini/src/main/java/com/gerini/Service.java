package com.gerini;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Service extends Thread {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private ArrayList<Account> accounts = new ArrayList<>();
    static List<Msg> messages = Collections.synchronizedList(new ArrayList<>()) ;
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
            String linea = in.readLine();
            String[] s = linea.split("-");
            for (String l : s ) {
                String[] cmds = l.split(" ", 2);
                if (cmds[0].isEmpty())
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
                    case "LOGIN":
                        while (!login(cmds[1])) {
                            out.println("ERR");
                            socket.close();
                            return;
                        }
                        break;
                    default:
                        out.println("ERR UNKNOWNCMD");
                        break;
                }
            }
            socket.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void add(String msg) throws IOException {
        if (msg != null && !msg.isEmpty()) {
            Msg m = new Msg(ID, name, msg);
            messages.add(m);
            out.println("OK ADDED " + ID);
            ID++;
        } else {
            out.println("ERR SYNTAX");
        }
    }

    private void remove(String sId) {
        if (sId == null || sId.isEmpty()) {
            out.println("ERR SYNTAX");
        } else {
            try {
                int id = Integer.parseInt(sId);
                if (id >= 0 && id < messages.size() && messages.get(id).removeElement(name)) {
                    out.println("OK DELETED");
                    ID--;
                } else {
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
        if (name == null || name.isEmpty()) {
            out.println("ERR SYNTAX");
            return false;
        } else {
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
