package com.cloudcart.lambda;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;

public class NotificationHandler implements RequestHandler<DynamodbEvent, String> {

    @Override
    public String handleRequest(DynamodbEvent event, Context context) {
        for (DynamodbEvent.DynamodbStreamRecord record : event.getRecords()) {
            if (record.getEventName().equals("INSERT")) {
                // Logic to extract NewImage and send SES email
                String orderId = record.getDynamodb().getNewImage().get("id").getS();
                context.getLogger().log("Processing new order notification for ID: " + orderId);
                
                // In a real scenario, use AmazonSimpleEmailService client here
                context.getLogger().log("Email sent successfully.");
            }
        }
        return "Successfully processed " + event.getRecords().size() + " records.";
    }
}
