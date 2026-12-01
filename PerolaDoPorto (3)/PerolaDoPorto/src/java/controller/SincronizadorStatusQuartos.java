package controller;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import model.DiariaQuartoDAO;

@WebListener
public class SincronizadorStatusQuartos implements ServletContextListener {

    private ScheduledExecutorService executor;

    @Override
    public void contextInitialized(ServletContextEvent event) {
        executor = Executors.newSingleThreadScheduledExecutor();
        executor.scheduleWithFixedDelay(new Runnable() {
            @Override
            public void run() {
                try {
                    if (!new DiariaQuartoDAO().sincronizarStatusQuartos()) {
                        Logger.getLogger(SincronizadorStatusQuartos.class.getName())
                                .log(Level.WARNING, "Não foi possível sincronizar o status dos quartos.");
                    }
                } catch (ClassNotFoundException e) {
                    Logger.getLogger(SincronizadorStatusQuartos.class.getName())
                            .log(Level.SEVERE, null, e);
                }
            }
        }, 0, 1, TimeUnit.MINUTES);
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        if (executor != null) {
            executor.shutdownNow();
        }
    }
}
