package com.splendor.hong.web.data;


import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SplendorGameData {

    @Id // 기본 키(Primary Key)임을 나타냅니다.
    private String gameId;

    @Lob // 대용량 텍스트 데이터를 저장할 수 있도록 합니다.
    private String gameStateJson;
}
