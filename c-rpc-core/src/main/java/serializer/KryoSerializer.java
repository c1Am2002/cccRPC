package serializer;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class KryoSerializer implements Serializer{
    //本身是线程不安全的，所以需要通过ThreadLocal保证每个线程只有一个Kryo
    private static final ThreadLocal<Kryo> KRYO_THREAD_LOCAL = ThreadLocal.withInitial(() ->{
        Kryo kryo = new Kryo();
        //设置动态序列化类，不提前注册，防止安全问题
        kryo.setRegistrationRequired(false);
        return kryo;
    });
    @Override
    public <T> byte[] serialize(T object) throws IOException {
        //首先，创建了一个ByteArrayOutputStream对象，它是一个用于在内存中以字节数组形式存储输出数据的流，后续会将序列化后的数据写入到这个流中。
        //接着，创建了一个Kryo库中的Output对象，并将ByteArrayOutputStream作为参数传入，Output对象用于接收Kryo在序列化过程中输出的数据，起到一个类似缓冲的作用，便于Kryo按照其内部的序列化规则将对象转换为字节形式并写入到对应的流中。
        //然后，通过KRYO_THREAD_LOCAL.get()获取当前线程对应的Kryo实例（由于前面通过ThreadLocal为每个线程维护了独立的Kryo对象，这里就能获取到本线程专属的那个），并调用其writeObject方法，将output（用于接收数据的输出对象）和要序列化的object对象作为参数传入，这样Kryo就会根据对象的结构、属性等信息按照自身的序列化规则将对象转换为字节序列，并写入到Output对象关联的ByteArrayOutputStream中。
        //最后，关闭Output对象（释放相关资源等），并将ByteArrayOutputStream中的字节数组（也就是序列化后的结果）通过toByteArray方法提取出来并返回，完成序列化操作。
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        Output output = new Output(byteArrayOutputStream);
        KRYO_THREAD_LOCAL.get().writeObject(output, object);
        output.close();
        return byteArrayOutputStream.toByteArray();
    }

    @Override
    public <T> T deserialize(byte[] bytes, Class<T> type) throws IOException {
        ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(bytes);
        Input input = new Input(byteArrayInputStream);
        T t = KRYO_THREAD_LOCAL.get().readObject(input, type);
        input.close();
        return t;
    }
}
