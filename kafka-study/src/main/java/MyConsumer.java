import org.apache.kafka.clients.consumer.*;

import java.time.Duration;
import java.util.Arrays;
import java.util.Properties;

public class MyConsumer {
    public static void main(String[] args) {
        Properties proper=new Properties();
        proper.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,"localhost:9092");
        proper.put(ConsumerConfig.GROUP_ID_CONFIG,"test-group");
        proper.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,"org.apache.kafka.common.serialization.StringDeserializer");
        proper.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,"org.apache.kafka.common.serialization.StringDeserializer");
        proper.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG,"earliest");
        Consumer<String,String> consumer=new KafkaConsumer<>(proper);
        consumer.subscribe(Arrays.asList("test"));
        while (true){
            ConsumerRecords<String,String> records=consumer.poll(Duration.ofMillis(1000));
            for (ConsumerRecord<String, String> record : records) {
                System.out.println("message: "+"["+record.value()+"] received with topic: "+record.topic()+"; partition: "+record.partition()+"; offset: "+record.offset());
            }
            consumer.commitSync();
        }
    }
}
