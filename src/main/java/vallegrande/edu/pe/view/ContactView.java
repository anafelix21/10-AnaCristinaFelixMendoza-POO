package vallegrande.edu.pe.view;

import vallegrande.edu.pe.controller.ContactController;
import vallegrande.edu.pe.model.Contact;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class ContactView extends JFrame {
    private final ContactController controller;
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;

    // 🎨 Paleta de colores
    private final Color PRIMARY = new Color(33, 150, 243);
    private final Color PRIMARY_DARK = new Color(25, 118, 210);
    private final Color DANGER = new Color(220, 53, 69);
    private final Color BG_LIGHT = new Color(245, 247, 250);
    private final Font BASE_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    public ContactView(ContactController controller) {
        super("Agenda MVC Swing - Vallegrande");
        this.controller = controller;

        // 📢 Mensaje de bienvenida con botón Aceptar
        JOptionPane.showMessageDialog(
                null,
                "¡Bienvenido a la Agenda de Contactos!\n\n" +
                        "Haz clic en 'Aceptar' para iniciar.",
                "Bienvenida",
                JOptionPane.INFORMATION_MESSAGE
        );

        initUI();
        loadContacts();
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        contentPanel.setBackground(BG_LIGHT);
        setContentPane(contentPanel);

        // 🔍 Barra de búsqueda
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel lblSearch = new JLabel("Buscar:");
        searchField = new JTextField(25);
        searchField.setFont(BASE_FONT);
        searchPanel.add(lblSearch);
        searchPanel.add(searchField);
        contentPanel.add(searchPanel, BorderLayout.NORTH);

        // 📋 Tabla de contactos
        tableModel = new DefaultTableModel(new String[]{"ID", "Nombre", "Email", "Teléfono"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setFont(BASE_FONT);
        table.setRowHeight(30);
        table.getTableHeader().setFont(BASE_FONT.deriveFont(Font.BOLD, 15f));
        table.setSelectionBackground(PRIMARY);
        table.setSelectionForeground(Color.WHITE);
        table.setFillsViewportHeight(true);

        // Filas alternas
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(235, 240, 245));
                }
                return c;
            }
        });

        // Ordenar columnas
        TableRowSorter<TableModel> sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        // Filtro dinámico
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            private void filter() {
                sorter.setRowFilter(RowFilter.regexFilter("(?i)" + searchField.getText()));
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        contentPanel.add(scrollPane, BorderLayout.CENTER);

        // 🔘 Botones de acción
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        buttonsPanel.setBackground(BG_LIGHT);

        JButton addBtn = createModernButton("Agregar", PRIMARY, PRIMARY_DARK);
        JButton deleteBtn = createModernButton("Eliminar", DANGER, DANGER.darker());

        buttonsPanel.add(addBtn);
        buttonsPanel.add(deleteBtn);

        contentPanel.add(buttonsPanel, BorderLayout.SOUTH);

        // Eventos
        addBtn.addActionListener(e -> showAddContactDialog());
        deleteBtn.addActionListener(e -> deleteSelectedContact());
    }

    private JButton createModernButton(String text, Color base, Color hover) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(base);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(8, 20, 8, 20));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        button.setBorderPainted(false);

        // Hover
        button.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { button.setBackground(hover); }
            @Override public void mouseExited(MouseEvent e) { button.setBackground(base); }
        });

        return button;
    }

    private void loadContacts() {
        tableModel.setRowCount(0); // Limpia la tabla
        List<Contact> contacts = controller.list(); // Trae los contactos del repositorio
        for (Contact c : contacts) {
            tableModel.addRow(new Object[]{c.id(), c.name(), c.email(), c.phone()});
        }
    }


    private void showAddContactDialog() {
        AddContactDialog dialog = new AddContactDialog(this, controller);
        dialog.setVisible(true);
        if (dialog.isSucceeded()) {
            loadContacts(); // Refresca la tabla
            showToast("Contacto agregado correctamente");
        }
    }

    private void deleteSelectedContact() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showToast("Seleccione un contacto para eliminar");
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow); // Para tablas filtradas
        String id = (String) tableModel.getValueAt(modelRow, 0);

        int confirm = JOptionPane.showConfirmDialog(this, "¿Seguro que desea eliminar este contacto?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean deleted = controller.delete(id); // Esto elimina del repositorio
            if (deleted) {
                loadContacts(); // ✅ Refresca la tabla después de borrar
                showToast("Contacto eliminado con éxito");
            }
        }
    }

    // 📢 Notificación tipo toast
    private void showToast(String message) {
        JWindow toast = new JWindow();
        toast.setBackground(new Color(0, 0, 0, 0));
        JLabel label = new JLabel(message, SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(new Color(0, 0, 0, 180));
        label.setForeground(Color.WHITE);
        label.setBorder(new EmptyBorder(10, 20, 10, 20));
        toast.add(label);
        toast.pack();
        toast.setLocationRelativeTo(this);
        toast.setVisible(true);

        new Timer(2000, e -> toast.dispose()).start();
    }
}
