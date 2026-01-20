package com.electronicsstore.ocsf;

import java.io.*;
import java.net.*;

public abstract class AbstractClient implements Runnable {
    
    private Socket clientSocket;
    private ObjectOutputStream output;
    private ObjectInputStream input;
    private Thread clientReader;
    private boolean readyToStop = false;
    private String host;
    private int port;

    public AbstractClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public final void openConnection() throws IOException {
        if (isConnected())
            return;

        try {
            clientSocket = new Socket(host, port);
            output = new ObjectOutputStream(clientSocket.getOutputStream());
            output.flush();
            input = new ObjectInputStream(clientSocket.getInputStream());
            clientReader = new Thread(this);
            readyToStop = false;
            clientReader.start();
        } catch (IOException ex) {
            try {
                closeAll();
            } catch (IOException closeEx) {}
            throw ex;
        }
    }

    public final void sendToServer(Object msg) throws IOException {
        if (clientSocket == null || output == null) {
            throw new IOException("Not connected to server");
        }
        synchronized (output) {
            output.writeObject(msg);
            output.reset();
            output.flush();
        }
    }

    public final void closeConnection() throws IOException {
        readyToStop = true;
        closeAll();
    }

    public final boolean isConnected() {
        return clientReader != null && clientReader.isAlive() && clientSocket != null;
    }

    public final int getPort() {
        return port;
    }

    public final void setPort(int port) {
        this.port = port;
    }

    public final String getHost() {
        return host;
    }

    public final void setHost(String host) {
        this.host = host;
    }

    public final InetAddress getInetAddress() {
        return clientSocket == null ? null : clientSocket.getInetAddress();
    }

    @Override
    public final void run() {
        connectionEstablished();

        try {
            while (!readyToStop) {
                try {
                    Object msg = input.readObject();
                    handleMessageFromServer(msg);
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
                connectionException(ex);
                return;
            }
        } catch (Exception ex) {
            if (!readyToStop) {
                try {
                    closeAll();
                } catch (IOException closeEx) {}
                connectionException(ex);
                return;
            }
        }

        if (!readyToStop) {
            try {
                closeAll();
            } catch (IOException ex) {}
            connectionClosed();
        }
    }

    protected void connectionEstablished() {}

    protected void connectionClosed() {}

    protected void connectionException(Exception exception) {}

    protected abstract void handleMessageFromServer(Object msg);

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
