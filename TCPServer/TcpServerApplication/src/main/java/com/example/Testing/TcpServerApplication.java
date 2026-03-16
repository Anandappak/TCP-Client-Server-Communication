package com.example.Testing;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.io.*;
import java.net.*;
import java.util.zip.CRC32;
@SpringBootApplication
public class TcpServerApplication implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(TcpServerApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
    	int port = 9090;  // Server port

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server listening on port " + port);

            while (true) {
                try (Socket clientSocket = serverSocket.accept()) {
                    System.out.println("Client connected: " + clientSocket.getInetAddress());

                    DataInputStream in = new DataInputStream(clientSocket.getInputStream());

                    // Read the length of incoming data (assuming client sends length first)
                    int length = in.readInt();
                    if (length <= 4) {
                        System.out.println("Invalid data length received.");
                        continue;
                    }

                    byte[] dataWithCrc = new byte[length];
                    in.readFully(dataWithCrc);

                    // Separate data and CRC
                    byte[] data = new byte[length - 4];
                    byte[] receivedCrcBytes = new byte[4];
                    System.arraycopy(dataWithCrc, 0, data, 0, length - 4);
                    System.arraycopy(dataWithCrc, length - 4, receivedCrcBytes, 0, 4);

                    // Convert received CRC bytes to long
                    long receivedCrc = ((receivedCrcBytes[0] & 0xFFL) << 24) |
                                       ((receivedCrcBytes[1] & 0xFFL) << 16) |
                                       ((receivedCrcBytes[2] & 0xFFL) << 8)  |
                                       ((receivedCrcBytes[3] & 0xFFL));

                    // Compute CRC32 on data
                    CRC32 crc32 = new CRC32();
                    crc32.update(data);
                    long computedCrc = crc32.getValue();

                    System.out.println("Received CRC: 0x" + Long.toHexString(receivedCrc));
                    System.out.println("Computed CRC: 0x" + Long.toHexString(computedCrc));

                    if (computedCrc == receivedCrc) {
                        System.out.println("CRC check PASSED.");
                        String receivedMessage = new String(data, "UTF-8");
                        System.out.println("Received message: " + receivedMessage);
                        // Process your data here
                    } else {
                        System.out.println("CRC check FAILED!");
                    }
                } catch (IOException e) {
                    System.err.println("Connection error: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Could not listen on port " + port);
            e.printStackTrace();
        }
    }
}
