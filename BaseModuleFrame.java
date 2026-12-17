import javax.swing.*;
import java.awt.*;

// OOP PILLAR 4: ABSTRACTION (abstract class with abstract methods)
// OOP PILLAR 2: INHERITANCE (inherits from JFrame, inherited by all 4 modules)
public abstract class BaseModuleFrame extends JFrame {

    public BaseModuleFrame(String title, int width, int height) {
        setTitle(title);
        setSize(width, height);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
    }

    // Abstract methods each module MUST override (OOP PILLAR 3: POLYMORPHISM)
    protected abstract void initComponents();
    protected abstract void loadData(String keyword);
    protected abstract void clearForm();

    // Shared reusable dialogs for consistent GUI & error handling
    protected void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    protected void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    protected void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Warning", JOptionPane.WARNING_MESSAGE);
    }

    protected boolean confirmAction(String message) {
        return JOptionPane.showConfirmDialog(this, message, "Confirm", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }
}
