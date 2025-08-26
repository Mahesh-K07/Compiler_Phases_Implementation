import java.util.*;
import java.util.regex.*;

public class MiniCompiler {

    static class Token {
        String type, value;
        Token(String type, String value) {
            this.type = type;
            this.value = value;
        }
        public String toString() {
            return "<" + type + ", " + value + ">";
        }
    }

    static class SymbolTableEntry {
        String type, name;
        SymbolTableEntry(String type, String name) {
            this.type = type;
            this.name = name;
        }
    }

    static Map<String, SymbolTableEntry> symbolTable;

    public static String compile(String input) {
        symbolTable = new HashMap<>();
        StringBuilder output = new StringBuilder();

        String[] lines = input.split(";");
        List<String> allIR = new ArrayList<>();

        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;

            output.append("\n--- Lexical Analysis ---\n");
            List<Token> tokens = lexicalAnalyzer(line + ";");
            tokens.forEach(t -> output.append(t).append("\n"));

            output.append("\n--- Syntax Analysis ---\n");
            if (!syntaxAnalyzer(tokens)) {
                output.append("Syntax Error in line: ").append(line).append("\n");
                continue;
            }
            output.append("Syntax Valid\n");

            output.append("\n--- Semantic Analysis ---\n");
            if (!semanticAnalyzer(tokens)) {
                output.append("Semantic Error in line: ").append(line).append("\n");
                continue;
            }
            output.append("Semantic Analysis Passed\n");

            List<String> ir = generateIntermediateCode(tokens);
            allIR.addAll(ir);
        }

        output.append("\n--- Intermediate Code ---\n");
        allIR.forEach(line -> output.append(line).append("\n"));

        output.append("\n--- Optimized Code ---\n");
        allIR.forEach(line -> output.append(line).append("\n"));

        output.append("\n--- Final Code (Assembly) ---\n");
        allIR.forEach(line -> output.append("MOV ").append(line).append("\n"));

        return output.toString();
    }

    private static List<Token> lexicalAnalyzer(String code) {
        List<Token> tokens = new ArrayList<>();
        Matcher matcher = Pattern.compile("(int|float|char)|([a-zA-Z_][a-zA-Z0-9_]*)|(\\d+)|([+\\-*/=;])").matcher(code);
        while (matcher.find()) {
            if (matcher.group(1) != null) tokens.add(new Token("TYPE", matcher.group(1)));
            else if (matcher.group(2) != null) tokens.add(new Token("IDENTIFIER", matcher.group(2)));
            else if (matcher.group(3) != null) tokens.add(new Token("NUMBER", matcher.group(3)));
            else if (matcher.group(4) != null) tokens.add(new Token("SYMBOL", matcher.group(4)));
        }
        return tokens;
    }

    private static boolean syntaxAnalyzer(List<Token> tokens) {
        if (tokens.size() != 7) return false;
        if (!tokens.get(0).type.equals("TYPE")) return false;
        if (!tokens.get(1).type.equals("IDENTIFIER")) return false;
        if (!tokens.get(2).value.equals("=")) return false;
        if (!(tokens.get(3).type.equals("NUMBER") || tokens.get(3).type.equals("IDENTIFIER"))) return false;
        if (!Arrays.asList("+", "-", "*", "/").contains(tokens.get(4).value)) return false;
        if (!(tokens.get(5).type.equals("NUMBER") || tokens.get(5).type.equals("IDENTIFIER"))) return false;
        if (!tokens.get(6).value.equals(";")) return false;
        return true;
    }

    private static boolean semanticAnalyzer(List<Token> tokens) {
        String lhs = tokens.get(1).value;
        String rhs1 = tokens.get(3).value;
        String rhs2 = tokens.get(5).value;

        // Check RHS identifiers are already declared
        if (tokens.get(3).type.equals("IDENTIFIER") && !symbolTable.containsKey(rhs1)) return false;
        if (tokens.get(5).type.equals("IDENTIFIER") && !symbolTable.containsKey(rhs2)) return false;

        // Insert LHS into symbol table
        if (symbolTable.containsKey(lhs)) return false; // Duplicate declaration
        symbolTable.put(lhs, new SymbolTableEntry(tokens.get(0).value, lhs));
        return true;
    }

    private static List<String> generateIntermediateCode(List<Token> tokens) {
        List<String> code = new ArrayList<>();
        String lhs = tokens.get(1).value;
        String op1 = tokens.get(3).value;
        String operator = tokens.get(4).value;
        String op2 = tokens.get(5).value;
        String t1 = "t" + (symbolTable.size() + 1);
        code.add(t1 + " = " + op1 + " " + operator + " " + op2);
        code.add(lhs + " = " + t1);
        return code;
    }
}
