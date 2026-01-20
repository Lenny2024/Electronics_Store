package com.electronicsstore.ocsf;

import java.io.*;
import java.net.*;
import java.util.*;

public class ConnectionToClient implements Runnable {
    
    private AbstractServer server;
    private Socket clientSocket;
    private ObjectInputStream input;
    private ObjectOutputStream output;
    private Thread clientReader;
    private boolean readyToStop = false;
    private Map<String, Object> savedInfo = new HashMap<>();

    ConnectionToClient(AbstractServer server, Socket clientSocket) throws IOException {
        this.server = server;
        this.clientSocket = clientSocket;
        clientSocket.setSoTimeout(0);
        
        output = new ObjectOutputStream(clientSocket.getOutputStream());
        output.flush();
        input = new ObjectInputStream(clientSocket.getInputStream());
        
        clientReader = new Thread(this);
        clientReader.start();
    }

    public void sendToClient(Object msg) throws IOException {
        if (clientSocket == null || output == null) {
            throw new IOException("Connection is closed");
        }
        synchronized (output) {
            output.writeObject(msg);
            output.reset();
            output.flush();
        }
    }

    public void close() throws IOException {
        readyToStop = true;
        closeAll();
    }

    public InetAddress getInetAddress() {
        return clientSocket == null ? null : clientSocket.getInetAddress();
    }

    @Override
    public String toString() {
        return clientSocket == null ? null : clientSocket.getInetAddress().getHostName() 
            + " (" + clientSocket.getInetAddress().getHostAddress() + ")";
    }

    public void setInfo(String infoType, Object info) {
        savedInfo.put(infoType, info);
    }

    public Object getInfo(String infoType) {
        return savedInfo.get(infoType);
    }

    @Override
    public void run() {
        try {
            while (!readyToStop) {
                try {
                    Object msg = input.readObject();
                    server.receiveMessageFromClient(msg, this);
                } catch (ClassNotFoundException ex) {} 
                catch (RuntimeException ex) {
                    throw ex;
                }
            }
        } catch (EOFException ex) {} 
        catch (IOException ex) {
            if (!readyToStop) {
                try {
                    closeAll();
                } catch (IOException closeEx) {}
                server.clientException(this, ex);
                return;
            }
        } catch (Exception ex) {
            if (!readyToStop) {
                try {
                    closeAll();
                } catch (IOException closeEx) {}
                server.clientException(this, ex);
                return;
            }
        }

        if (!readyToStop) {
            try {
                closeAll();
            } catch (IOException ex) {}
            server.clientDisconnected(this);
        }
    }

    private void closeAll() throws IOException {
        try {
            if (clientSocket != null)
                clientSocket.close();
            if (input != null)
                input.close();
            if (output != null)
                output.close();
        } finally {
            clientSocket = null;
            input = null;
            output = null;
        }
    }
}
