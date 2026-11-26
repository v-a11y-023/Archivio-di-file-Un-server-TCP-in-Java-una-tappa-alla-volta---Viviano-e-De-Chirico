package com.evoluzione;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class ClientHandler extends Thread {
    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;

    public ClientHandler(Socket s) throws IOException {
        this.socket = s;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

    }

    @Override
    public void run() {
        try (socket; in; out) {
            String richiesta = in.readLine();
            String[] parti = richiesta.trim().split("\\s+");
            if (parti.length > 2) {
                out.println("ERR SYNTAX");
                out.println();
            } else if (parti.length < 2) {
                out.println("ERR SYNTAX");
                out.println();
            }
            // Accetta solo lettere, numeri, _ e - seguiti da .txt (es. "prova.txt",
            // "doc_1.txt")
            else if (!parti[1].matches("[a-zA-Z0-9_-]+\\.txt")) {
                out.println("ERR SYNTAX");
                out.println();
                return;
            }

            else {

                if (parti[0].equals("LEGGI")) {
                    if (parti[1].equals(null) || parti[1].equals("LEGGI")) {
                        out.println("ERR SYNTAX");
                        out.println();
                    }
                    String nomeFile = parti[1];
                    File cartella = new File("collaborazione/src/documenti");
                    File file = new File(cartella, nomeFile);
                    System.out.println(file.getAbsolutePath());
                    boolean presente = file.isFile();
                    if (presente == true) {
                        try (BufferedReader lettoreFile = new BufferedReader(
                                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
                            out.println("OK FILE");
                            out.println();

                            String riga;
                            while ((riga = lettoreFile.readLine()) != null) {
                                out.println(riga);
                            }

                        } catch (IOException e) {
                            out.println("ERR READ"); // File presente, ma impossibile da aprire in lettura
                            out.println();
                        }
                    } else {
                        out.println("ERR NOTFOUND"); // Nome valido, ma file assente o percorso che non indica un file
                        out.println();
                    }

                }else{
                    out.println("ERR UNKNOWNCMD");
                    out.println();
                }
            }

        } catch (IOException e) {
            System.err.println("Errore nella comunicazione con il client: " + e.getMessage());
        }

    }
}
