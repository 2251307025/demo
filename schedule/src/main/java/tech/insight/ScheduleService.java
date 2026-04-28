package tech.insight;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.locks.LockSupport;

public class ScheduleService {

    Trigger trigger=new Trigger();
    ExecutorService executorService = Executors.newFixedThreadPool(6);
    void schedule(Runnable task,long delay) {
        Job job=new Job();
        job.setTask(task);
        job.setStartTime(System.currentTimeMillis()+delay);
        job.setDelay(delay);
        trigger.queue.offer(job);
        trigger.wakeUp();
    }
    // 等待合适的时间,把对应的任务放入线程池中执行
    class Trigger{
        PriorityBlockingQueue<Job> queue=new PriorityBlockingQueue<>();
        Thread thread=new Thread(()->{
            while (true){
                while (queue.isEmpty()){
                    LockSupport.park();
                }
                Job latestJob=queue.peek();
                if (latestJob.getStartTime()<System.currentTimeMillis()){
                    latestJob=queue.poll();
                    executorService.execute(latestJob.getTask());
                    Job nextJob=new Job();
                    nextJob.setTask(latestJob.getTask());
                    nextJob.setStartTime(latestJob.getStartTime()+latestJob.getDelay());
                    nextJob.setDelay(latestJob.getDelay());
                    queue.offer(nextJob);
                }else {
                    LockSupport.parkUntil(latestJob.getStartTime());
                }
            }
        });
        {
            System.out.println("触发器启动");
            thread.start();
        }
        void wakeUp(){
            LockSupport.unpark(thread);
        }
    }
}
