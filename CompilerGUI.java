
import javax.swing.*;
import java.awt.*;

public class CompilerGUI {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Mini Compiler");

        JTextArea input = new JTextArea(10, 50);
        JTextArea output = new JTextArea(30, 50);
        JButton compile = new JButton("Compile");

        // Set background and foreground for text areas
        input.setBackground(Color.BLACK);
        input.setForeground(Color.WHITE);
        output.setBackground(Color.BLACK);
        output.setForeground(Color.GREEN);  // For contrast and output readability

        // Optional: set caret color for visibility
        input.setCaretColor(Color.WHITE);
        output.setCaretColor(Color.GREEN);

        output.setEditable(false);
        JScrollPane inScroll = new JScrollPane(input);
        JScrollPane outScroll = new JScrollPane(output);

        compile.addActionListener(e -> {
            String code = input.getText();
            String result = MiniCompiler.compile(code);
            output.setText(result);
        });

        frame.getContentPane().setBackground(Color.BLACK); // Set frame background
        frame.setLayout(new FlowLayout());

        JLabel inputLabel = new JLabel("Input Code:");
        inputLabel.setForeground(Color.WHITE);
        JLabel outputLabel = new JLabel("Compiler Output:");
        outputLabel.setForeground(Color.WHITE);

        frame.add(inputLabel);
        frame.add(inScroll);
        frame.add(compile);
        frame.add(outputLabel);
        frame.add(outScroll);

        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}
