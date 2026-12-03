package com.evoluzione;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class ClientHandler extends Thread {
    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;

    public ClientHandler(Socket s) throws IOException {
        this.socket = s;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

    
    
    
    
    }


//metodo per punto 5 per non stare a stampare la risposta ogni volta

private void inviaRisposta(int codice, String frase, String tipo, String contenuto) {
    // Calcola la lunghezza esatta in byte (fondamentale se ci sono lettere accentate!)
    byte[] byteContenuto = contenuto.getBytes(StandardCharsets.UTF_8);

    out.println(codice + " " + frase);
    out.println("Content-Type: " + tipo);
    out.println("Content-Length: " + byteContenuto.length);
    out.println(); // Riga vuota che separa intestazioni e corpo
    out.print(contenuto);
    out.flush(); // Assicura che i dati vengano inviati subito
}



    // Inizio punto 2




    @Override
    public void run() {
        // rimpiazzo con il punto 3
        String[][] AllowedExt = {
                { "txt", "text/plain; charset=utf-8" },
                { "md", "text/markdown; charset=utf-8" },
                { "csv", "text/csv; charset=utf-8" },
        };
        try (socket; in; out) {
            String richiesta = in.readLine();
            String[] parti = richiesta.trim().split("\\s+");
            if (parti.length > 3) {
                inviaRisposta(400, "Bad Request", "text/plain; charset=utf-8", "Richiesta non supportata");
                out.println();
            } else if (parti.length < 3) {
                inviaRisposta(400, "Bad Request", "text/plain; charset=utf-8", "Richiesta non supportata");
                out.println();
            }
            
            // Accetta solo lettere, numeri, _ e - seguiti da .txt (es. "prova.txt",
            // "doc_1.txt")
            else if (parti[1].contains(".") || parti[1].contains(" ")|| !parti[1].startsWith("/") || !parti[2].startsWith("ARCH/")) {
                inviaRisposta(400, "Bad Request", "text/plain; charset=utf-8", "Richiesta non supportata");
                out.println();
                return;
            }
            else if (!parti[2].endsWith("1.0")){
                inviaRisposta(505, "Version Not Supported", "text/plain; charset=utf-8", "Versione non supportata");
            }

            else {

                if (parti[0].equals("LEGGI")) {
                    if (parti[1].equals(null) || parti[1].equals("LEGGI")) {
                        inviaRisposta(400, "Bad Request", "text/plain; charset=utf-8", "Richiesta non supportata");
                    }

                    String nomeFile = parti[1];
                    int count = 0;

                    for (int i = 0; i < 3; i++) {
                        count = count + 1;
                        String NF;
                        // adattato a richiesta della tappa 3
                        NF = nomeFile + "." + AllowedExt[i][0];
                        System.out.println(NF);
                        File cartella = new File("collaborazione/src/documenti");
                        File file = new File(cartella, NF);
                        System.out.println(file.getAbsolutePath());
                        boolean presente = file.isFile();
                        if (presente == true) {
                            byte[] dati = Files.readAllBytes(file.toPath());
                            String contenuto = new String(dati, StandardCharsets.UTF_8);
                            count = 0;
                            try (BufferedReader lettoreFile = new BufferedReader(
                                    new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
                                // stampa per punto 4
                                out.println("200 OK ");
                                out.println("Content-Type: " + AllowedExt[i][1]);
                                out.println("Content-Length: " + dati.length);
                                out.println();
                                out.print(contenuto);
                                return;

                            } catch (IOException e) {
                                inviaRisposta(500, "Internal Server Error", "text/plain; charset=utf-8", "Problema del sv");
                            }

                        } else {
                            if (count == 3) {
                                 inviaRisposta(404, "Not Found", "text/plain; charset=utf-8", "File \"" + nomeFile + "\" non trovato.");
                                count = 0;
                            }

                        }
                    }

                } else {
                    inviaRisposta(501, "Not Implemented", "text/plain; charset=utf-8", "Comando \"" + parti[0] + "\" non supportato.");
                }
            }

        } catch (IOException e) {
            System.err.println("Errore nella comunicazione con il client: " + e.getMessage());
        }

    }
}
