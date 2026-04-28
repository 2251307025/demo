
import com.kkk.jedis.util.JedisConnectionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import redis.clients.jedis.Jedis;

public class JedisTest {
    private Jedis jedis;

    @BeforeEach
    void beforeAll() {
        jedis= JedisConnectionFactory.getJedis();
//        jedis.auth("123456");
        jedis.select(0);
    }

    @Test
    void testString() {
        String result = jedis.set("name", "zansan");
        System.out.println(result);
        String name = jedis.get("name");
        System.out.println(name);
    }
    @AfterEach
    void tearDown() {
        if (jedis != null) {
            jedis.close();
        }
    }
}
