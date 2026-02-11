package protocol;
import lombok.Getter;
@Getter
/**
 * 协议消息的类型枚举
 *
 */
public enum protocolMessageTypeEnum {
    REQUEST(0),
    RESPONSE(1),
    HEART_BEAT(2),
    OTHERS(3);

    private final int key;

    protocolMessageTypeEnum(int key) {
        this.key = key;
    }

    /**
     * 根据 key 获取枚举
     *
     * @param key
     * @return
     */
    public static protocolMessageTypeEnum getEnumByKey(int key) {
        for (protocolMessageTypeEnum anEnum : protocolMessageTypeEnum.values()) {
            if (anEnum.key == key) {
                return anEnum;
            }
        }
        return null;
    }
}
