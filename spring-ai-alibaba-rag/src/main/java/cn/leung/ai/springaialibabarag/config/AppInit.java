package cn.leung.ai.springaialibabarag.config;


import io.milvus.common.clientenum.ConsistencyLevelEnum;
import io.milvus.v2.client.MilvusClientV2;
import io.milvus.v2.common.ConsistencyLevel;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

@Component
public class AppInit {

    @Resource
    private MilvusClientV2 milvusClientV2;

    @PostConstruct
    public void initMilvus() {
        // 是的，这是在 Milvus 向量数据库中创建一个 Collection（类似关系数据库中的"表"）
        // createCollection() 需要传入 CreateCollectionReq 参数，例如：
        // CreateCollectionReq createCollectionReq = CreateCollectionReq.builder()
        //         .collectionName("your_collection_name")
        //         .dimension(1536) // 向量维度，根据实际使用的 Embedding 模型设置
        //         .build();
        // milvusClientV2.createCollection(createCollectionReq);
        milvusClientV2.createCollection(
            io.milvus.v2.service.collection.request.CreateCollectionReq.builder()
                    .collectionName("test")
                    .dimension(1536)
                    .consistencyLevel(ConsistencyLevel.STRONG)
                    .build()
        );
    }
}
