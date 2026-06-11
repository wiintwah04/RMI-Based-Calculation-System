import java.rmi.Remote;
import java.rmi.RemoteException;

public interface Calculator extends Remote {

    double evaluate(String expression, String mode) throws RemoteException;
}
