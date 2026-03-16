package com.example.Testing;

import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.zip.CRC32;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@SpringBootApplication
public class TcpClientApplication implements CommandLineRunner {

	public static void main(String[] args) {
		SpringApplication.run(TcpClientApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {

		String serverIP = "localhost"; // Change to server IP if needed
        int serverPort = 9090;

        // Sample data to send
        String message = "Hello, this is a test message from client!";
        byte[] data = message.getBytes();

        try (Socket socket = new Socket(serverIP, serverPort)) {
            System.out.println("Connected to server");

            DataOutputStream out = new DataOutputStream(socket.getOutputStream());

            // Calculate CRC32
            CRC32 crc32 = new CRC32();
            crc32.update(data);
            long crcValue = crc32.getValue();

            // Convert CRC32 to 4 bytes (big-endian)
            byte[] crcBytes = new byte[4];
            crcBytes[0] = (byte) ((crcValue >> 24) & 0xFF);
            crcBytes[1] = (byte) ((crcValue >> 16) & 0xFF);
            crcBytes[2] = (byte) ((crcValue >> 8) & 0xFF);
            crcBytes[3] = (byte) (crcValue & 0xFF);

            // Combine data and CRC
            byte[] fullPayload = new byte[data.length + 4];
            System.arraycopy(data, 0, fullPayload, 0, data.length);
            System.arraycopy(crcBytes, 0, fullPayload, data.length, 4);

            // Send length first
            out.writeInt(fullPayload.length);

            // Send data + CRC
            out.write(fullPayload);

            System.out.println("Data with CRC sent to server.");

        } catch (IOException e) {
            System.err.println("Error connecting or sending to server: " + e.getMessage());
        }
	}
}
