import java.io.IOException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/CalculatorServlet")
public class CalculatorServlet extends HttpServlet {

    private Calculator calc;
    private final List<String> history =
            Collections.synchronizedList(new ArrayList<>());

    @Override
    public void init() throws ServletException {
        connectRMI();
    }

    private void connectRMI() {
        try {
            Registry registry = LocateRegistry.getRegistry("10.47.92.100", 1098);
            calc = (Calculator) registry.lookup("CalcService");
            System.out.println("Connected to RMI Calculator service.");
        } catch (Exception e) {
            calc = null;
            e.printStackTrace();
        }
    }

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp) throws IOException {

        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json; charset=UTF-8");

        StringBuilder json = new StringBuilder();
        json.append("[");

        synchronized (history) {
            for (int i = 0; i < history.size(); i++) {
                json.append("\"")
                    .append(history.get(i).replace("\"", "\\\""))
                    .append("\"");
                if (i < history.size() - 1) {
                    json.append(",");
                }
            }
        }

        json.append("]");
        resp.getWriter().print(json.toString());
    }

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp) throws IOException {

        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("text/plain; charset=UTF-8");

        String expr = req.getParameter("expression");
        String mode = req.getParameter("mode");

        if (expr == null || expr.trim().isEmpty()) {
            resp.getWriter().print("Error: Empty Expression");
            return;
        }

        if (mode == null || (!mode.equals("DEG") && !mode.equals("RAD"))) {
            mode = "RAD";
        }

        if (calc == null) {
            connectRMI();
            if (calc == null) {
                resp.getWriter().print("Error: RMI Server Not Running");
                return;
            }
        }

        try {
            double result = calc.evaluate(expr.trim(), mode);

            if (Double.isNaN(result) || Double.isInfinite(result)) {
                resp.getWriter().print("undefined");
                return;
            }


            String entry = expr + " = " + result;

            synchronized (history) {
                history.add(0, entry);
                if (history.size() > 50) {
                    history.remove(history.size() - 1);
                }
            }

            resp.getWriter().print(result);

        } catch (Exception e) {
            resp.getWriter().print("Error: Invalid Expression");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req,
                            HttpServletResponse resp) throws IOException {

        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("text/plain; charset=UTF-8");

        String indexParam = req.getParameter("index");
        String clearAll = req.getParameter("clearAll");

        synchronized (history) {

            if (clearAll != null) {
                history.clear();
                resp.getWriter().print("History cleared");
                return;
            }

            if (indexParam != null) {
                try {
                    int idx = Integer.parseInt(indexParam);

                    if (idx >= 0 && idx < history.size()) {
                        history.remove(idx);
                        resp.getWriter().print("Deleted index " + idx);
                    } else {
                        resp.getWriter().print("Invalid index");
                    }

                } catch (NumberFormatException e) {
                    resp.getWriter().print("Invalid index format");
                }

                return;
            }

            resp.getWriter().print("No action specified");
        }
    }


}