package wci.ide.ideimpl;

import wci.ide.IDEControl;

import javax.swing.*;
import javax.swing.event.TreeSelectionEvent;
import javax.swing.event.TreeSelectionListener;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import javax.swing.tree.TreeSelectionModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/*
CallStackFrame
La ventana de pila de llamadas del IDE Pascal
 */

public class CallStackFrame extends JInternalFrame implements ActionListener, TreeSelectionListener {
    private BorderLayout contentBorderLayout;
    private GridBagLayout controlGridBagLayout;
    private JScrollPane scrollPane;
    private JPanel controlPanel;
    private JTree callTree;
    private JLabel nameLabel;
    private JTextField nameText;
    private JLabel valueLabel;
    private JTextField valueText;
    private JButton changeButton;

    private IDEControl control;
    private DefaultTreeModel treeModel;
    private DefaultMutableTreeNode root;
    private DefaultMutableTreeNode currentRoutineNode;
    private int routineNodeIndex;
    private int variableNodeIndex;

    /*
    Constructor
     */
    public CallStackFrame() {
        try {
            initGuiComponents();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /*
    Constructor
    @param control, el control del IDE
     */
    public CallStackFrame(IDEControl control) {
        this();
        this.control = control;

        changeButton.addActionListener(this);
    }

    /*
    Inicializa los componentes GUI
    @throws Exception si ocurrio un error
     */
    void initGuiComponents() throws Exception {
        this.contentBorderLayout = new BorderLayout();
        this.controlGridBagLayout = new GridBagLayout();
        this.scrollPane = new JScrollPane();
        this.controlPanel = new JPanel();
        this.callTree = new JTree();
        this.nameLabel = new JLabel();
        this.nameText = new JTextField();
        this.valueLabel = new JLabel();
        this.valueText = new JTextField();
        this.changeButton = new JButton();

        this.setIconifiable(true);
        this.setMaximizable(true);
        this.setResizable(true);
        this.getContentPane().setLayout(contentBorderLayout);
        this.getContentPane().add(scrollPane, BorderLayout.CENTER);
        this.getContentPane().add(controlPanel, BorderLayout.SOUTH);
        scrollPane.getViewport().add(callTree, null);

        callTree.setFont(new Font("Courier", 0, 12));
        callTree.setDoubleBuffered(true);
        callTree.setEditable(false);
        callTree.setEnabled(true);

        nameLabel.setText("Nombre:");
        nameText.setEditable(false);
        nameText.setText("");

        valueLabel.setText("Valor:");
        valueText.setMinimumSize(new Dimension(45, 20));
        valueText.setPreferredSize(new Dimension(45, 20));
        valueText.setEditable(false);
        valueText.setText("");

        changeButton.setEnabled(false);
        changeButton.setText("Cambiar");

        controlPanel.setBorder(BorderFactory.createLoweredBevelBorder());
        controlPanel.setLayout(controlGridBagLayout);
        controlPanel.add(nameLabel, new GridBagConstraints(0, 0, 1, 1, 0.0, 0.0, GridBagConstraints.EAST, GridBagConstraints.BOTH, new Insets(5, 5, 0, 0), 0, 0));
        controlPanel.add(nameText, new GridBagConstraints(1, 0, 2, 1, 1.0, 0.0, GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(5, 5, 0, 5), 2, 0));
        controlPanel.add(valueLabel, new GridBagConstraints(0, 1, 1, 1, 0.0, 0.0, GridBagConstraints.EAST, GridBagConstraints.BOTH, new Insets(5, 5, 5, 0), 0, 0));
        controlPanel.add(valueText, new GridBagConstraints(1, 1, 1, 1, 1.0, 0.0, GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(5, 5, 5, 0), 0, 0));
        controlPanel.add(changeButton, new GridBagConstraints(2, 1, 1, 1, 0.0, 0.0, GridBagConstraints.WEST, GridBagConstraints.BOTH, new Insets(5, 5, 5, 5), 0, 0));
    }

    /*
    Incializa el arbol de la pila de llamadas
     */
    public void initialize() {
        // Elimina el arbol viejo del panel de desplazamiento
        if (callTree != null) {
            scrollPane.getViewport().remove(callTree);
        }

        // Crea un nuevo arbol
        root = new DefaultMutableTreeNode("La invocación más reciente en la cima.");
        treeModel = new DefaultTreeModel(root);
        callTree = new JTree(treeModel);
        callTree.getSelectionModel().setSelectionMode(TreeSelectionModel.SINGLE_TREE_SELECTION);
        callTree.addTreeSelectionListener(this);

        nameText.setText("");
        valueText.setText("");
        changeButton.setEnabled(false);

        routineNodeIndex = 0;
    }

    /*
    Agrega una rutina invocada al arbol de la pila de llamadas
    @param level, el nivel de anidacion de la rutina
    @param header, el cabecero de la rutina
     */
    public void addRoutine(String level, String header) {
        RoutineNodeInfo info = new RoutineNodeInfo(level, header);
        currentRoutineNode = new DefaultMutableTreeNode(info);

        treeModel.insertNodeInto(currentRoutineNode, root, routineNodeIndex++);
        variableNodeIndex = 0;
    }

    /*
    Agrega una variable local al arbol de la pila de llamadas
    @param name, el nombre de la variable
    @param value, el valor de la variable
     */
    public void addVariable(String name, String value) {
        VariableNodeInfo info = new VariableNodeInfo(name, value);
        DefaultMutableTreeNode variableNode = new DefaultMutableTreeNode(info);

        treeModel.insertNodeInto(variableNode, currentRoutineNode, variableNodeIndex++);
    }

    /*
    Completa el arbol de la pila de llamadas
     */
    public void complete() {
        // Expande todos los nodos
        for (int i = 0; i < callTree.getRowCount(); i++) {
            callTree.expandRow(i);
        }

        // Inserta el nuevo arbol en el panel deslizable
        scrollPane.getViewport().add(callTree, null);
    }

    /*
    Despachador de evento del boton
    @param event, el evento del boton
     */
    @Override
    public void actionPerformed(ActionEvent event) {
        Object button = event.getSource();

        if (button == changeButton) {
            changeButtonAction();
        }
    }

    /*
    Manejador de evento del boton "Cambiar"
     */
    private void changeButtonAction() {
        control.sendToDebuggerProcess("assign " + nameText.getText() + " " + valueText.getText() + ";");
    }

    /*
    Manejador de evento de seleccion del arbol
    @param event, el evento de seleccion
     */
    @Override
    public void valueChanged(TreeSelectionEvent event) {
        TreePath path = event.getPath();
        DefaultMutableTreeNode node = (DefaultMutableTreeNode) path.getPath()[path.getPathCount() - 1];
        Object info = node.getUserObject();

        // Solo opera con nodos de variables
        if (info instanceof VariableNodeInfo) {
            nameText.setText(((VariableNodeInfo) info).name);
            valueText.setText(((VariableNodeInfo) info).value);

            // Permite cambiar solo los valores de variables escalares
            char firstChar = ((VariableNodeInfo) info).value.charAt(0);
            boolean changeable = (firstChar != '[') && (firstChar != '{');
            valueText.setEditable(changeable);
            changeButton.setEnabled(changeable);
        }
    }

    /*
    Informacion para un nodo de arbol de rutina
     */
    private class RoutineNodeInfo {
        private String level; // nivel de anidacion de la rutina
        private String header; // cadena de texto del cabecero de la rutina

        /*
        Constructor
        @param level, el nivel de anidacion de la rutina
        @param header, la cadena de texto del cabecero de la rutina
         */
        private RoutineNodeInfo(String level, String header) {
            this.header = header;
            this.level = level;
        }

        /*
        @return la etiqueta de nodo
         */
        @Override
        public String toString() {
            return level + " " + header;
        }
    }

    /*
    Informacion para un nodo de arbol de variable
     */
    private class VariableNodeInfo {
        private String name; // Nombre de la variable
        private String value; // Valor de la variable

        /*
        Constructor
        @param name, el nombre de la variable
        @param value, el valor de la variable
         */
        private VariableNodeInfo(String name, String value) {
            this.name = name;
            this.value = value;
        }

        /*
        @return la etiqueta del nodo
         */
        @Override
        public String toString() {
            return name + ": " + value;
        }
    }
}
