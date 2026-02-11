package serializer;

import java.io.*;

public class JDKserializer implements Serializer{
    @Override
    //序列化
    public <T> byte[] serialize(T object) throws IOException {
        //字节数组输出流
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        //对象输出流 用于将java对象转化为字节流 通过包裹outputStream 将字节流的内容写入到里面 之后返回字节数组输出流就可以了
        ObjectOutputStream objectOutputStream = new ObjectOutputStream(outputStream);
        objectOutputStream.writeObject(object);
        objectOutputStream.close();
        return outputStream.toByteArray();
    }

    @Override
    //反序列化
    public <T> T deserialize(byte[] bytes, Class<T> type) throws IOException {
        ByteArrayInputStream inputStream = new ByteArrayInputStream(bytes);
        ObjectInputStream objectInputStream = new ObjectInputStream(inputStream);
        try {
          return (T) objectInputStream.readObject();
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }finally {
            objectInputStream.close();
        }
    }
}
