import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class RMIServerMain {

    public static void main(String[] args) {
        try {
        	
        	System.setProperty("java.rmi.server.hostname", "10.47.92.100");
        	
            Calculator calc = new CalculatorImp();
            Registry registry = LocateRegistry.createRegistry(1098);
            registry.rebind("CalcService", calc);
            System.out.println("RMI Calculator Server Running...");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
