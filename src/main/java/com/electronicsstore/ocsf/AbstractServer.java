package com.electronicsstore.ocsf;

import java.io.*;
import java.net.*;
import java.util.*;

public abstract class AbstractServer implements Runnable {
    
    private ServerSocket serverSocket = null;
    private Thread connectionListener;
    private int port;
    private int timeout = 500;
    private int backlog = 10;
    private List<ConnectionToClient> clientConnections = Collections.synchronizedList(new ArrayList<>());
    private boolean readyToStop = false;

    public AbstractServer(int port) {
        this.port = port;
    }

    public final void listen() throws IOException {
        if (!isListening()) {
            if (serverSocket == null) {
                serverSocket = new ServerSocket(port, backlog);
            }
            serverSocket.setSoTimeout(timeout);
            readyToStop = false;
            connectionListener = new Thread(this);
            connectionListener.start();
        }
    }

    public final void stopListening() {
        readyToStop = true;
    }

    public final void close() throws IOException {
        if (serverSocket == null)
            return;
        stopListening();

        try {
            serverSocket.close();
        } finally {
            synchronized (clientConnections) {
                for (ConnectionToClient client : clientConnections) {
                    try {
                        client.close();
                    } catch (Exception ex) {}
                }
            }
            serverSocket = null;
            serverClosed(null);
        }
    }

    public void sendToAllClients(Object msg) {
        synchronized (clientConnections) {
            for (ConnectionToClient client : clientConnections) {
                try {
                    client.sendToClient(msg);
                } catch (Exception ex) {}
            }
        }
    }

    public final boolean isListening() {
        return connectionListener != null && connectionListener.isAlive();
    }

    public final ConnectionToClient[] getClientConnections() {
        synchronized (clientConnections) {
            return clientConnections.toArray(new ConnectionToClient[0]);
        }
    }

    public final int getNumberOfClients() {
        return clientConnections.size();
    }

    public final int getPort() {
        return port;
    }

    public final void setPort(int port) {
        this.port = port;
    }

    public final void setTimeout(int timeout) {
        this.timeout = timeout;
    }

    public final void setBacklog(int backlog) {
        this.backlog = backlog;
    }

    @Override
    public final void run() {
        serverStarted();

        try {
            while (!readyToStop) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    ConnectionToClient client = new ConnectionToClient(this, clientSocket);
                    synchronized (clientConnections) {
                        clientConnections.add(client);
                    }
                    clientConnected(client);
                } catch (SocketTimeoutException e) {} 
                catch (IOException e) {
                    if (!readyToStop) {
                        listeningException(e);
                    }
                }
            }
        } finally {
            readyToStop = true;
            connectionListener = null;
            serverStopped();
        }
    }

    final void clientDisconnected(ConnectionToClient client) {
        synchronized (clientConnections) {
            clientConnections.remove(client);
        }
        clientDisconnected(client, null);
    }

    final void clientException(ConnectionToClient client, Throwable exception) {
        synchronized (clientConnections) {
            clientConnections.remove(client);
        }
        clientDisconnected(client, exception);
    }

    final void receiveMessageFromClient(Object msg, ConnectionToClient client) {
        handleMessageFromClient(msg, client);
    }

    protected void clientConnected(ConnectionToClient client) {}

    protected void clientDisconnected(ConnectionToClient client, Throwable exception) {}

    protected void serverStarted() {}

    protected void serverStopped() {}

    protected void serverClosed(Exception exception) {}

    protected void listeningException(Throwable exception) {}

    protected abstract void handleMessageFromClient(Object msg, ConnectionToClient client);
}
