package com.acme.cxf.client;

import com.acme.cxf.api.HelloService;
import com.acme.cxf.security.UTPasswordCallback;
import org.apache.cxf.endpoint.Client;
import org.apache.cxf.frontend.ClientProxy;
import org.apache.cxf.ws.security.wss4j.WSS4JOutInterceptor;
import javax.xml.namespace.QName;
import jakarta.xml.ws.Service;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class SecureClientDemo {
  public static void main(String[] args) throws Exception {
    URL wsdl = new URL("http://localhost:8080/services/hello-secure?wsdl");

    QName qname = new QName("http://api.cxf.acme.com/", "HelloService");

    Service svc = Service.create(wsdl, qname);
    HelloService port = svc.getPort(HelloService.class);

    // Configurer WS-Security pour ajouter UsernameToken
    Client client = ClientProxy.getClient(port);
    
    Map<String, Object> outProps = new HashMap<>();
    outProps.put("action", "UsernameToken");
    outProps.put("passwordType", "PasswordText");
    outProps.put("user", "student");
    outProps.put("passwordCallbackRef", new UTPasswordCallback(Map.of("student", "secret123")));

    WSS4JOutInterceptor wssOut = new WSS4JOutInterceptor(outProps);
    client.getOutInterceptors().add(wssOut);

    System.out.println("=== Test avec credentials valides ===");
    System.out.println(port.sayHello("SecureClient"));
    System.out.println("Personne trouvée : " + port.findPersonById("P-888").getName());
  }
}

