package com.mycompany.finverse.ui;

import com.mycompany.finverse.dao.NewsEventDao;
import com.mycompany.finverse.model.NewsEvent;
import java.awt.BorderLayout;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

public class NewsTickerPanel extends JPanel {
    private final JLabel headline=new JLabel(); private final NewsEventDao news=new NewsEventDao(); private List<NewsEvent> events=List.of(); private int index;
    public NewsTickerPanel(){setLayout(new BorderLayout());setBackground(FinverseTheme.TEXT_PRIMARY);headline.setForeground(FinverseTheme.BG_CANVAS);headline.setFont(FinverseTheme.vt(20));add(headline);reload();new Timer(5000,e->next()).start();}
    public final void reload(){try{events=news.recent(8);}catch(Exception ignored){events=List.of();}index=0;next();}
    private void next(){headline.setText(events.isEmpty()?"  MARKET WIRE // Waiting for fresh market news..." : "  MARKET WIRE // "+events.get(index++%events.size()).getHeadline());}
}
