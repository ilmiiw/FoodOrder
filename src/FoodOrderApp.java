import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.text.NumberFormat;
import java.util.*;
import java.util.List;

public class FoodOrderApp extends JFrame {

    JTextArea buyerChat, sellerChat;
    JTextField buyerInput;
    JPanel sellerRequestContainer;

    JTable table;
    DefaultTableModel model;
    int requestCounter = 1;

    // REQUEST AKTIF (buat Cheapest)
    List<Integer> lastRequestRows = new ArrayList<>();

    Font fontMain = new Font("Segoe UI", Font.PLAIN, 14);
    Font fontBold = new Font("Segoe UI", Font.BOLD, 14);

    Color bg = new Color(255,245,248);
    Color card = Color.WHITE;
    Color primary = new Color(236,72,153);

    NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id","ID"));

    public FoodOrderApp() {
        setTitle("Food Ordering System");
        setSize(1250,600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(1,3,12,12));
        getContentPane().setBackground(bg);

        buyerPanel();
        foodCatalogPanel();
        sellerPanel();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ================= BUYER =================
    void buyerPanel() {
        JPanel panel = new JPanel(new BorderLayout(8,8));
        panel.setBackground(bg);
        panel.setBorder(BorderFactory.createTitledBorder("🧑 Buyer Chat"));

        buyerChat = new JTextArea();
        buyerChat.setEditable(false);
        buyerChat.setFont(fontMain);

        buyerInput = input("Send request...");
        JButton send = button("Send");

        send.addActionListener(e -> sendMessage());
        buyerInput.addActionListener(e -> sendMessage());

        panel.add(new JScrollPane(buyerChat), BorderLayout.CENTER);
        panel.add(buyerInput, BorderLayout.NORTH);
        panel.add(send, BorderLayout.SOUTH);
        add(panel);
    }

    void sendMessage() {
        String text = buyerInput.getText().trim();
        if (text.isEmpty() || text.startsWith("Send")) return;

        buyerChat.append("You: " + text + "\n");
        sellerChat.append("Buyer: " + text + "\n");

        sellerRequestContainer.add(createRequest(text));
        sellerRequestContainer.revalidate();

        buyerInput.setText("");
    }

    // ================= FOOD =================
    void foodCatalogPanel() {
        JPanel panel = new JPanel(new BorderLayout(8,8));
        panel.setBackground(bg);
        panel.setBorder(BorderFactory.createTitledBorder("🍔 Food Catalog"));

        model = new DefaultTableModel(
                new String[]{"Menu","Price","Status","Action"},0
        );

        table = new JTable(model);
        table.setRowHeight(32);
        table.setFont(fontMain);
        table.getTableHeader().setFont(fontBold);
        table.getTableHeader().setBackground(primary);
        table.getTableHeader().setForeground(Color.WHITE);

        table.getColumn("Action").setCellRenderer(new BtnRender());
        table.getColumn("Action").setCellEditor(new BtnEditor());

        // CLICK ROW READY = INVOICE
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int r = table.getSelectedRow();
                if (r == -1) return;
                if (model.getValueAt(r,2).equals("Ready")) {
                    showInvoice(r);
                }
            }
        });

        JButton cheapest = button("💸 Cheapest (This Request)");
        cheapest.addActionListener(e -> showCheapestCurrentReq());

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(cheapest, BorderLayout.SOUTH);
        add(panel);
    }

    // ================= SELLER =================
    void sellerPanel() {
        JPanel panel = new JPanel(new BorderLayout(8,8));
        panel.setBackground(bg);
        panel.setBorder(BorderFactory.createTitledBorder("👨‍🍳 Seller"));

        sellerChat = new JTextArea();
        sellerChat.setEditable(false);
        sellerChat.setFont(fontMain);

        sellerRequestContainer = new JPanel();
        sellerRequestContainer.setLayout(new BoxLayout(sellerRequestContainer, BoxLayout.Y_AXIS));
        sellerRequestContainer.setBackground(bg);

        panel.add(new JScrollPane(sellerChat), BorderLayout.NORTH);
        panel.add(new JScrollPane(sellerRequestContainer), BorderLayout.CENTER);
        add(panel);
    }

    // ================= REQUEST =================
    JPanel createRequest(String text) {
        JPanel c = new JPanel();
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setBackground(card);
        c.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JLabel title = new JLabel("📦 Request #" + requestCounter++ + ": " + text);
        title.setFont(fontBold);

        JTextField m1=input("Menu"), p1=input("Price");
        JTextField m2=input("Menu"), p2=input("Price");
        JTextField m3=input("Menu"), p3=input("Price");

        JButton send = button("Send Menus");
        JButton done = button("Done");

        List<Integer> reqRows = new ArrayList<>();

        send.addActionListener(e -> {
            reqRows.clear();
            addMenuTrack(m1,p1,reqRows);
            addMenuTrack(m2,p2,reqRows);
            addMenuTrack(m3,p3,reqRows);

            lastRequestRows = reqRows;

            buyerChat.append("📨 Seller sent menu list\n");
            sellerChat.append("✅ Menu sent\n");

            m1.setEnabled(false);p1.setEnabled(false);
            m2.setEnabled(false);p2.setEnabled(false);
            m3.setEnabled(false);p3.setEnabled(false);
            send.setEnabled(false);
        });

        done.addActionListener(e -> {
            for(int r:reqRows){
                if(model.getValueAt(r,2).equals("Ordered")){
                    model.setValueAt("Ready",r,2);
                    model.setValueAt("Ready",r,3);
                }
            }
            buyerChat.append("🍽️ Your food is READY!\n");
            done.setEnabled(false);
        });

        c.add(title);
        c.add(row(m1,p1));
        c.add(row(m2,p2));
        c.add(row(m3,p3));
        c.add(send);
        c.add(done);

        return c;
    }

    // ================= CHEAPEST =================
    void showCheapestCurrentReq() {
        if(lastRequestRows.isEmpty()) return;

        int min=Integer.MAX_VALUE,row=lastRequestRows.get(0);
        for(int r:lastRequestRows){
            int p=Integer.parseInt(model.getValueAt(r,1).toString().replaceAll("\\D",""));
            if(p<min){min=p;row=r;}
        }

        table.setRowSelectionInterval(row,row);
        buyerChat.append("💸 Cheapest (this request): "
                +model.getValueAt(row,0)+" ("+model.getValueAt(row,1)+")\n");
    }

    // ================= TABLE =================
    class BtnRender extends JButton implements TableCellRenderer {
        public Component getTableCellRendererComponent(JTable t,Object v,boolean s,boolean f,int r,int c){
            setText(v.toString());
            setBackground(primary);
            setForeground(Color.WHITE);
            return this;
        }
    }

    class BtnEditor extends DefaultCellEditor {
        JButton b; int r;
        BtnEditor() {
            super(new JTextField());
            b = button("");
            b.addActionListener(e -> click());
        }
        public Component getTableCellEditorComponent(JTable t,Object v,boolean s,int row,int c){
            r=row; b.setText(v.toString()); return b;
        }
        void click() {
            if(model.getValueAt(r,2).equals("Available")){
                model.setValueAt("Ordered",r,2);
                model.setValueAt("Ordered",r,3);
                buyerChat.append("🛒 Ordered: "+model.getValueAt(r,0)+"\n");
            }
        }
    }

    // ================= INVOICE =================
    void showInvoice(int r) {
        JTextArea a=new JTextArea(
                "INVOICE\n----------------\n"+
                "Item: "+model.getValueAt(r,0)+
                "\nPrice: "+model.getValueAt(r,1)+
                "\nStatus: PAID\n----------------"
        );
        a.setFont(new Font("Monospaced",Font.PLAIN,12));
        JOptionPane.showMessageDialog(this,new JScrollPane(a),"Invoice",JOptionPane.INFORMATION_MESSAGE);
    }

    // ================= HELPERS =================
    JTextField input(String ph){
        JTextField f=new JTextField(ph);
        f.setFont(fontMain);
        f.setForeground(Color.GRAY);
        f.addFocusListener(new java.awt.event.FocusAdapter(){
            public void focusGained(java.awt.event.FocusEvent e){
                if(f.getText().equals(ph)){f.setText("");f.setForeground(Color.BLACK);}
            }
            public void focusLost(java.awt.event.FocusEvent e){
                if(f.getText().isEmpty()){f.setText(ph);f.setForeground(Color.GRAY);}
            }
        });
        return f;
    }

    JPanel row(JTextField a,JTextField b){
        JPanel p=new JPanel(new GridLayout(1,2,6,6));
        p.setBackground(card);
        p.add(a);p.add(b);
        return p;
    }

    void addMenuTrack(JTextField m,JTextField p,List<Integer> rows){
        if(m.getText().startsWith("Menu")||p.getText().startsWith("Price")) return;
        int price=Integer.parseInt(p.getText().replaceAll("\\D",""));
        model.addRow(new Object[]{m.getText(),rupiah.format(price),"Available","Order"});
        rows.add(model.getRowCount()-1);
    }

    JButton button(String t){
        JButton b=new JButton(t);
        b.setFont(fontBold);
        b.setBackground(primary);
        b.setForeground(Color.WHITE);
        return b;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(FoodOrderApp::new);
    }
}
