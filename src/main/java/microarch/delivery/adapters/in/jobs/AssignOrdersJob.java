package microarch.delivery.adapters.in.jobs;

import microarch.delivery.core.application.commands.AssignOrderCommand;
import microarch.delivery.core.application.commands.AssignOrderCommandHandler;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Quartz-джоб автоматического назначения заказов на курьеров.
 *
 * <p>
 * Запускается по расписанию и назначает первый не назначенный заказ на ближайшего свободного курьера.
 */
@Component
public class AssignOrdersJob implements Job {

    @Autowired
    private AssignOrderCommandHandler handler;

    @Override
    public void execute(JobExecutionContext context) {
        handler.handle(AssignOrderCommand.create());
    }
}
