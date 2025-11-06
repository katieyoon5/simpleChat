// This file contains material supporting section 3.7 of the textbook:
// "Object Oriented Software Engineering" and is issued under the open-source
// license found at www.lloseng.com 

package edu.seg2105.client.backend;

import ocsf.client.*;

import java.io.*;

import edu.seg2105.client.common.*;

/**
 * This class overrides some of the methods defined in the abstract
 * superclass in order to give more functionality to the client.
 *
 * @author Dr Timothy C. Lethbridge
 * @author Dr Robert Lagani&egrave;
 * @author Fran&ccedil;ois B&eacute;langer
 */
public class ChatClient extends AbstractClient
{
  //Instance variables **********************************************
  
  /**
   * The interface type variable.  It allows the implementation of 
   * the display method in the client.
   */
  ChatIF clientUI; 
  private String loginID; 

  
  //Constructors ****************************************************
  
  /**
   * Constructs an instance of the chat client.
   *
   * @param host The server to connect to.
   * @param port The port number to connect on.
   * @param clientUI The interface type variable.
   */
  
  public ChatClient(String loginID, String host, int port, ChatIF clientUI) 
    throws IOException 
  {
    super(host, port); //Call the superclass constructor
    this.clientUI = clientUI;
    this.loginID = loginID; 
    openConnection();
  }

  
  //Instance methods ************************************************
  public String getLoginID() {
	    return loginID;
	  }
  /**
   * This method handles all data that comes in from the server.
   *
   * @param msg The message from the server.
   */
  public void handleMessageFromServer(Object msg) 
  {
    clientUI.display(msg.toString());
    
    
  }

  /**
   * This method handles all data coming from the UI            
   *
   * @param message The message from the UI.    
   */
  public void handleMessageFromClientUI(String message)
  {
    try
    {
    	//check if message starts with # then dont send to server then check what command it is else sendtoserver
    	if (message.startsWith("#")) {
    		handleCommand(message);
    	}
    	else {
    		sendToServer(message);
    	}
      
    }
    catch(IOException e)
    {
      clientUI.display
        ("Could not send message to server.  Terminating client.");
      quit();
    }
  }
  
  private void handleCommand(String command) throws IOException {
	  //checks the commands 
	  if (command.equals("#quit")) {
		  this.closeConnection();
		  System.exit(0);
	  }
	  else if (command.equals("#logoff")) {
		  //dont want to call system.exit(0) want to AbstractClient.closeConnection 
		  closeConnection(); 
	  }
	  
	  else if (command.equals("#sethost")) {
		  //call accessor isConnected() if not then openConnection in Abstract client 
		  if (this.isConnected()) {
              System.out.println("Error: Client is logged in"); }
          else {
        	  String newHost = command.substring(9).trim();
              setHost(newHost);
              clientUI.display("Host set to: " + newHost);
              
          }
	  }
	  
	  else if (command.equals("#setport")) {
		  if (this.isConnected()) {
              System.out.println("Error: Client is logged in"); }
          else {
        	  int newPort = Integer.parseInt(command.substring(9).trim());
              setPort(newPort);
              clientUI.display("Port set to: " + newPort);
              
          }
		  
	  }
	  else if (command.equals("#login")) {
		  if (this.isConnected()) {
              System.out.println("Error: Client is logged in"); }
          else {
        	  this.openConnection(); } 
		  
		  
	  }
	  else if (command.equals("#gethost")) {
		  System.out.println("The host is " + this.getHost());
		  
	  }
	  else if (command.equals("#getport")) {
		  System.out.println("The Port is " + this.getPort());
		  
	  }
		  
  }
  
  /**
   * This method terminates the client.
   */
  public void quit()
  {
    try
    {
      closeConnection();
    }
    catch(IOException e) {}
    System.exit(0);
  }
  
  
  //implement the hoook method 
  @Override
  protected void connectionException(Exception exception) {
	  clientUI.display("The server has shut down");  
	  System.exit(0); 
  
  }
  
  @Override 
  protected void connectionClosed() {
	  clientUI.display("Connection closed");
  }
 
  
  @Override
  protected void connectionEstablished() {
      try {
          sendToServer("#login " + loginID);
      } catch (IOException e) {
          clientUI.display("Error: Unable to send login ID to server");
      }
  }
  
  
  
}
//End of ChatClient class
