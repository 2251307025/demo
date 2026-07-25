import org.apache.kafka.clients.producer.*;

import java.util.Properties;


public class MyProducer {
    public static void main(String[] args) throws Exception {
        Properties proper=new Properties();
        proper.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,"localhost:9092");
        proper.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,"org.apache.kafka.common.serialization.StringSerializer");
        proper.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,"org.apache.kafka.common.serialization.StringSerializer");
        Producer<String,String> producer=new KafkaProducer<>(proper);
        for (int i = 0; i < 100; i++) {
            // 同步发送
            ProducerRecord<String,String> record=new ProducerRecord<>("test",i+"key",i+"value");
            RecordMetadata recordMetadata = producer.send(record).get();
            String topic = recordMetadata.topic();
            int partition = recordMetadata.partition();
            long offset = recordMetadata.offset();
            String message = recordMetadata.toString();
            System.out.println("message: "+"["+message+"] sended with topic: "+topic+"; partition: "+partition+"; offset: "+offset);
            // 异步发送
//            producer.send(record, new Callback() {
//                @Override
//                public void onCompletion(RecordMetadata recordMetadata, Exception e) {
//                    if (e!=null){
//                        System.out.println("消息发送失败"+e.getMessage());
//                        e.printStackTrace();
//                    }else {
//                        String topic = recordMetadata.topic();
//                        int partition = recordMetadata.partition();
//                        long offset = recordMetadata.offset();
//                        String message = recordMetadata.toString();
//                        System.out.println("message: "+"["+message+"] sended with topic: "+topic+"; partition: "+partition+"; offset: "+offset);
//                    }
//                }
//            });



        }
    }
}
