package com.leandro.producthub.integration.job.messaging;

import com.leandro.producthub.integration.job.service.JobService;
import com.rabbitmq.client.Channel;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;

@Slf4j
@Component
@AllArgsConstructor
public class JobMessageListener {

    private final JobService jobService;

    @RabbitListener(queues = JobMessageConfig.QUEUE_NAME)
    public void receiveMessage(JobMessageDTO message,
                               Channel channel,
                               @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) throws IOException {

        String jobId = message.getJobId();
        try {

            Instant startedAt = Instant.now();

            int recordsProcessed = jobService.processJob(jobId);

            Instant finishedAt = Instant.now();

            jobService.update(startedAt, finishedAt, recordsProcessed, jobId);

            channel.basicAck(deliveryTag, false);
        } catch (Exception ex) {
            log.error("Failed to receive message in the queue. jobId={} erro={}", jobId, ex.getMessage(), ex);
            channel.basicNack(deliveryTag, false, false);
        }
    }
}

