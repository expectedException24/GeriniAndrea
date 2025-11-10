package com.gerini;

public class Msg {
    int id;
    String autore;
    String testo;

    public Msg(int id, String autore, String testo) {
        this.id = id;
        this.autore = autore;
        this.testo = testo;
    }
    public boolean removeElement(String name){
        if (this.autore.equals(name)) {
            return true;
        }return false;
    }
    @Override
    public String toString() {
        return "Msg [id=" + id + ", autore=" + autore + ", testo=" + testo + "]";
    }
    
}
