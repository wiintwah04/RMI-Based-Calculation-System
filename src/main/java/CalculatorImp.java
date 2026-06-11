import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;

public class CalculatorImp extends UnicastRemoteObject implements Calculator {

    protected CalculatorImp() throws RemoteException {
        super();
    }

    @Override
    public double evaluate(String expr, String mode) throws RemoteException {
        expr = preprocess(expr);
        expr = autoCloseParentheses(expr);
        List<String> postfix = infixToPostfix(expr);
        return evalPostfix(postfix, mode);
    }

    private String preprocess(String expr) {
        expr = expr.replaceAll("\\s+", "");
        expr = expr.replace("π", "(" + Math.PI + ")");
        expr = expr.replace("√", "sqrt");
        expr = expr.replaceAll("(?<=[0-9\\.\\)])(?=[(a-zA-Z])", "*");
        expr = expr.replaceAll("\\)\\(", ")*(");
        return expr;
    }

    private String autoCloseParentheses(String expr) {
        int open = 0;
        for (char c : expr.toCharArray()) {
            if (c == '(') open++;
            if (c == ')') open--;
        }
        while (open-- > 0) expr += ")";
        return expr;
    }

    private int prec(String op) {
        switch (op) {
            case "+": case "-": return 1;
            case "*": case "/": return 2;
            case "^": return 3;
        }
        return 0;
    }

    private boolean rightAssoc(String op) {
        return "^".equals(op);
    }

    private List<String> infixToPostfix(String expr) {
        List<String> out = new ArrayList<>();
        Stack<String> ops = new Stack<>();

        for (int i = 0; i < expr.length();) {
            char c = expr.charAt(i);

            if (Character.isDigit(c) || c == '.' ||
                (c == '-' && (i == 0 || "+-*/^(".contains(String.valueOf(expr.charAt(i - 1)))))) {

                StringBuilder number = new StringBuilder();

                if (c == '-') {
                    number.append('-');
                    i++;
                }

                while (i < expr.length() &&
                      (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == '.')) {
                    number.append(expr.charAt(i));
                    i++;
                }

                out.add(number.toString());
                continue;
            }

            if (Character.isLetter(c)) {
                StringBuilder func = new StringBuilder();
                while (i < expr.length() && Character.isLetter(expr.charAt(i))) {
                    func.append(expr.charAt(i));
                    i++;
                }
                ops.push(func.toString());
                continue;
            }

            if (c == '(') {
                ops.push("(");
            } else if (c == ')') {
                while (!ops.isEmpty() && !ops.peek().equals("(")) {
                    out.add(ops.pop());
                }
                if (!ops.isEmpty()) ops.pop();
                if (!ops.isEmpty() && Character.isLetter(ops.peek().charAt(0))) {
                    out.add(ops.pop());
                }
            } else {
                String op = String.valueOf(c);
                while (!ops.isEmpty() &&
                      (prec(ops.peek()) > prec(op) ||
                      (prec(ops.peek()) == prec(op) && !rightAssoc(op)))) {
                    out.add(ops.pop());
                }
                ops.push(op);
            }

            i++;
        }

        while (!ops.isEmpty()) {
            out.add(ops.pop());
        }

        return out;
    }

    private double evalPostfix(List<String> pf, String mode) {
        Stack<Double> st = new Stack<>();

        for (String t : pf) {
            if (t.matches("-?[0-9.]+")) {
                st.push(Double.parseDouble(t));
            } else if (t.equals("sin")) {
                st.push(Math.sin(adjust(st.pop(), mode)));
            } else if (t.equals("cos")) {
                st.push(Math.cos(adjust(st.pop(), mode)));
            } else if (t.equals("tan")) {
                st.push(Math.tan(adjust(st.pop(), mode)));
            } else if (t.equals("sqrt")) {
                st.push(Math.sqrt(st.pop()));
            } else {
                if (st.size() < 2) return Double.NaN;

                double b = st.pop();
                double a = st.pop();

                switch (t) {
                    case "+": st.push(a + b); break;
                    case "-": st.push(a - b); break;
                    case "*": st.push(a * b); break;
                    case "/":
                        if (b == 0) return Double.NaN;
                        st.push(a / b);
                        break;
                    case "^": st.push(Math.pow(a, b)); break;
                }
            }
        }

        return st.isEmpty() ? Double.NaN : st.pop();
    }

    private double adjust(double x, String mode) {
        return "DEG".equals(mode) ? x * Math.PI / 180 : x;
    }
}