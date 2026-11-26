package com.evoluzione;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServerArchivio {
    public void avviami() {

        try (ServerSocket server = new ServerSocket(3000)) {
            System.out.println("Server avviato sulla porta 3000...");
            while (true) {
                Socket s = server.accept();
                ClientHandler ch = new ClientHandler(s);
                ch.start();
            }

        } catch (IOException e) {
            System.err.println("Errore del server: " + e.getMessage());
        } 
    }


    }



        

      

    
