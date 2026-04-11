# API 接口测试报告

- 测试时间：2026-04-11 11:02:41
- 测试范围：除 Dify 相关接口外的全部 HTTP 接口
- 测试地址：`http://localhost:8080`

## POST /auth/login

### 1. 对应接口
登录

### 2. 传入参数
```text
Content-Type: application/x-www-form-urlencoded
username=apitest01
password=<redacted>
```

### 3. 得到的结果
HTTP 200
```json
{
    "code":  200,
    "data":  {
                 "accountId":  22709,
                 "avatarUrl":  "http://113.47.144.200:9005/ddtimage/834cf65d-58f6-484d-9fd2-db9b1e097f8a-avatar-test.txt?X-Amz-Algorithm=AWS4-HMAC-SHA256\u0026X-Amz-Credential=name%2F20260411%2Fus-east-1%2Fs3%2Faws4_request\u0026X-Amz-Date=20260411T030042Z\u0026X-Amz-Expires=604800\u0026X-Amz-SignedHeaders=host\u0026X-Amz-Signature=9b5fc7f8d3e2072a941e9f7fd46e3cf830a6c00039d89bae62ac209922cb4c65",
                 "email":  "apitest01@example.com",
                 "expire":  "2026-04-18 11:01:25.571",
                 "role":  1,
                 "token": "<redacted-token>",
                 "username":  "API Test"
             },
    "message":  "操作成功"
}
```

## GET /auth/askcode

### 1. 对应接口
发送验证码

### 2. 传入参数
```text
Query:
  email=apitest-register@example.com
  type=register
```

### 3. 得到的结果
HTTP 200
```json
{
    "code":  200,
    "message":  "操作成功",
    "data":  null
}
```

## POST /auth/register

### 1. 对应接口
注册

### 2. 传入参数
```text
Query/Form:
  accountNumber=apitest02
  username=APITest2
  password=<redacted>
  email=apitest-register@example.com
  code=000000
  role=1
```

### 3. 得到的结果
HTTP 200
```json
{
    "code":  400,
    "message":  "验证码不正确或已过期",
    "data":  null
}
```

## POST /auth/reset_password

### 1. 对应接口
重置密码

### 2. 传入参数
```text
Query/Form:
  email=apitest01@example.com
  code=000000
  password=<redacted>
```

### 3. 得到的结果
HTTP 200
```json
{
    "code":  400,
    "message":  "验证码已过期，请重新请求",
    "data":  null
}
```

## POST /api/minio/presigned-put

### 1. 对应接口
生成 MinIO 预签名上传地址

### 2. 传入参数
```text
{
  "pathPrefix": "api-tests",
  "expirySeconds": 600,
  "items": [
    {
      "clientId": "rgb-case-1",
      "modeType": "RGB",
      "rgbFileName": "demo.jpg"
    }
  ]
}
```

### 3. 得到的结果
HTTP 200
```json
{
    "code":  200,
    "message":  "操作成功",
    "data":  [
                 {
                     "clientId":  "rgb-case-1",
                     "mediaType":  "RGB",
                     "rgbObjectKey":  "api-tests/rgb/1e0b7a9e6626433a9d6a588c56d8942b_demo.jpg",
                     "rgbPutUrl":  "http://113.47.144.200:9005/ddtimage/api-tests/rgb/1e0b7a9e6626433a9d6a588c56d8942b_demo.jpg?X-Amz-Algorithm=AWS4-HMAC-SHA256\u0026X-Amz-Credential=name%2F20260411%2Fus-east-1%2Fs3%2Faws4_request\u0026X-Amz-Date=20260411T030127Z\u0026X-Amz-Expires=600\u0026X-Amz-SignedHeaders=host\u0026X-Amz-Signature=3d9245ec5aa6322bb033be10dce86f767062700110711ff96f961866034ff2c4",
                     "rgbGetUrl":  "http://113.47.144.200:9005/ddtimage/api-tests/rgb/1e0b7a9e6626433a9d6a588c56d8942b_demo.jpg?X-Amz-Algorithm=AWS4-HMAC-SHA256\u0026X-Amz-Credential=name%2F20260411%2Fus-east-1%2Fs3%2Faws4_request\u0026X-Amz-Date=20260411T030127Z\u0026X-Amz-Expires=604800\u0026X-Amz-SignedHeaders=host\u0026X-Amz-Signature=b04fd08e4a46bb60e3f51e4faedbdae1324833ad4837bc54d9689fa2ce9aaeed",
                     "irObjectKey":  null,
                     "irPutUrl":  null,
                     "irGetUrl":  null
                 }
             ]
}
```

## GET /api/detection/result/{batchId}

### 1. 对应接口
查询检测结果

### 2. 传入参数
```text
Path:
  batchId=5a0b61c16b784458a22fb5062327e25c
Header:
  Authorization=Bearer <redacted-token>
```

### 3. 得到的结果
HTTP 200
```json
{
    "code":  200,
    "message":  "操作成功",
    "data":  {
                 "status":  "COMPLETED",
                 "progress":  100,
                 "totalCount":  5,
                 "finishedCount":  5,
                 "fileResult":  null
             }
}
```

## GET /api/detection/record/all

### 1. 对应接口
按用户分页查询检测任务

### 2. 传入参数
```text
Query:
  accountId=22705
  pageNum=1
  pageSize=2
Header:
  Authorization=Bearer <redacted-token>
```

### 3. 得到的结果
HTTP 200
```json
{
    "code":  200,
    "message":  "操作成功",
    "data":  {
                 "records":  [
                                 {
                                     "id":  60,
                                     "accountId":  22705,
                                     "batchId":  "fc1369f46e4041e695c3b0cb8dfe078d",
                                     "taskName":  "1111",
                                     "modeType":  "FUSION",
                                     "totalCount":  1,
                                     "successCount":  1,
                                     "failCount":  0,
                                     "status":  "COMPLETED",
                                     "notifyEmail":  null,
                                     "resultZipUrl":  null,
                                     "createTime":  "2026-04-08T11:41:13",
                                     "updateTime":  "2026-04-08T11:41:49"
                                 },
                                 {
                                     "id":  59,
                                     "accountId":  22705,
                                     "batchId":  "5a0b61c16b784458a22fb5062327e25c",
                                     "taskName":  "00001_批量",
                                     "modeType":  "FUSION",
                                     "totalCount":  5,
                                     "successCount":  5,
                                     "failCount":  0,
                                     "status":  "COMPLETED",
                                     "notifyEmail":  "2307020324@s.upc.edu.cn",
                                     "resultZipUrl":  "http://113.47.144.200:9005/ddtimage/detect-zip/5a0b61c16b784458a22fb5062327e25c.zip?X-Amz-Algorithm=AWS4-HMAC-SHA256\u0026X-Amz-Credential=name%2F20260408%2Fus-east-1%2Fs3%2Faws4_request\u0026X-Amz-Date=20260408T113954Z\u0026X-Amz-Expires=604800\u0026X-Amz-SignedHeaders=host\u0026X-Amz-Signature=2591d9bd5e7859ebccd69e8c078f691a0a9033b8a8077f014ad01b6320a237b2",
                                     "createTime":  "2026-04-08T11:39:47",
                                     "updateTime":  "2026-04-08T11:39:54"
                                 }
                             ],
                 "total":  19,
                 "size":  2,
                 "current":  1,
                 "pages":  10
             }
}
```

## GET /api/detection/record/allTasks

### 1. 对应接口
分页查询全部检测任务

### 2. 传入参数
```text
Query:
  pageNum=1
  pageSize=2
Header:
  Authorization=Bearer <redacted-token>
```

### 3. 得到的结果
HTTP 200
```json
{
    "code":  200,
    "message":  "操作成功",
    "data":  {
                 "records":  [
                                 {
                                     "id":  62,
                                     "accountId":  22709,
                                     "batchId":  "cd491e6619b2426d932579f588419f63",
                                     "taskName":  "api-test-rgb-single",
                                     "modeType":  "RGB",
                                     "totalCount":  1,
                                     "successCount":  0,
                                     "failCount":  1,
                                     "status":  "FAILED",
                                     "notifyEmail":  null,
                                     "resultZipUrl":  null,
                                     "createTime":  "2026-04-11T02:58:48",
                                     "updateTime":  "2026-04-11T02:58:50"
                                 },
                                 {
                                     "id":  61,
                                     "accountId":  22708,
                                     "batchId":  "b88446df65d04969b71da3dab179b752",
                                     "taskName":  "api-test",
                                     "modeType":  "RGB",
                                     "totalCount":  1,
                                     "successCount":  0,
                                     "failCount":  1,
                                     "status":  "FAILED",
                                     "notifyEmail":  null,
                                     "resultZipUrl":  null,
                                     "createTime":  "2026-04-09T15:26:48",
                                     "updateTime":  "2026-04-09T15:26:49"
                                 }
                             ],
                 "total":  57,
                 "size":  2,
                 "current":  1,
                 "pages":  29
             }
}
```

## GET /api/detection/record/files

### 1. 对应接口
查询任务文件明细

### 2. 传入参数
```text
Query:
  taskId=59
Header:
  Authorization=Bearer <redacted-token>
```

### 3. 得到的结果
HTTP 200
```json
{
    "code":  200,
    "message":  "操作成功",
    "data":  [
                 {
                     "id":  75,
                     "taskId":  59,
                     "fileName":  "00001.jpg",
                     "mediaType":  "IMAGE",
                     "originalRgbUrl":  "http://113.47.144.200:9005/ddtimage/rgb/c9f9f7feb9f646da90e26a1f01ac704d_00001.jpg",
                     "originalIrUrl":  "http://113.47.144.200:9005/ddtimage/ir/cd9e4e6328bc43379d37e72ab5365ebd_00001.jpg",
                     "resultRgbUrl":  null,
                     "resultIrUrl":  null,
                     "resultFusionUrl":  "http://113.47.144.200:9005/ddtimage/res_390f5163-7241-4dab-bf91-047e078b74bc.jpg",
                     "jsonResultUrl":  "http://113.47.144.200:9005/ddtimage/res_40da0b47-3455-44be-9df8-63d5a73b7357.json",
                     "detectCount":  16,
                     "status":  "SUCCESS",
                     "errorMsg":  null,
                     "createTime":  "2026-04-08T11:39:47"
                 },
                 {
                     "id":  76,
                     "taskId":  59,
                     "fileName":  "00002.jpg",
                     "mediaType":  "IMAGE",
                     "originalRgbUrl":  "http://113.47.144.200:9005/ddtimage/rgb/2d965195d9904264b0000984888989b9_00002.jpg",
                     "originalIrUrl":  "http://113.47.144.200:9005/ddtimage/ir/06cfa64174dd449586a69ee221d2c841_00002.jpg",
                     "resultRgbUrl":  null,
                     "resultIrUrl":  null,
                     "resultFusionUrl":  "http://113.47.144.200:9005/ddtimage/res_815b3548-fea1-43ec-ae81-2792f0290c24.jpg",
                     "jsonResultUrl":  "http://113.47.144.200:9005/ddtimage/res_8280d721-aeb6-4734-87a0-5c742c54fe80.json",
                     "detectCount":  7,
                     "status":  "SUCCESS",
                     "errorMsg":  null,
                     "createTime":  "2026-04-08T11:39:47"
                 },
                 {
                     "id":  77,
                     "taskId":  59,
                     "fileName":  "00003.jpg",
                     "mediaType":  "IMAGE",
                     "originalRgbUrl":  "http://113.47.144.200:9005/ddtimage/rgb/2285496ccc3748c2a13eb5cfacf8e735_00003.jpg",
                     "originalIrUrl":  "http://113.47.144.200:9005/ddtimage/ir/8400ab6f89d749329d9753843ce8214d_00003.jpg",
                     "resultRgbUrl":  null,
                     "resultIrUrl":  null,
                     "resultFusionUrl":  "http://113.47.144.200:9005/ddtimage/res_8a84d96d-63ce-477e-af1a-0b725603c941.jpg",
                     "jsonResultUrl":  "http://113.47.144.200:9005/ddtimage/res_ca370216-5b31-475c-ae6f-f3324e976c02.json",
                     "detectCount":  3,
                     "status":  "SUCCESS",
                     "errorMsg":  null,
                     "createTime":  "2026-04-08T11:39:47"
                 },
                 {
                     "id":  78,
                     "taskId":  59,
                     "fileName":  "00004.jpg",
                     "mediaType":  "IMAGE",
                     "originalRgbUrl":  "http://113.47.144.200:9005/ddtimage/rgb/6001091a20694c2c9a09f240e77417e5_00004.jpg",
                     "originalIrUrl":  "http://113.47.144.200:9005/ddtimage/ir/b00a2eebf1df47368d70719f1b0c368e_00004.jpg",
                     "resultRgbUrl":  null,
                     "resultIrUrl":  null,
                     "resultFusionUrl":  "http://113.47.144.200:9005/ddtimage/res_008ed95a-c32b-40cb-90ba-e0bfa7c411a6.jpg",
                     "jsonResultUrl":  "http://113.47.144.200:9005/ddtimage/res_aadf9e28-d99e-4df0-87d9-49eef3e8e320.json",
                     "detectCount":  6,
                     "status":  "SUCCESS",
                     "errorMsg":  null,
                     "createTime":  "2026-04-08T11:39:47"
                 },
                 {
                     "id":  79,
                     "taskId":  59,
                     "fileName":  "00005.jpg",
                     "mediaType":  "IMAGE",
                     "originalRgbUrl":  "http://113.47.144.200:9005/ddtimage/rgb/994e9fc80f65468296a448a6b1680d94_00005.jpg",
                     "originalIrUrl":  "http://113.47.144.200:9005/ddtimage/ir/7185d94d0edb40b6acebcdb0f8c85bd4_00005.jpg",
                     "resultRgbUrl":  null,
                     "resultIrUrl":  null,
                     "resultFusionUrl":  "http://113.47.144.200:9005/ddtimage/res_d150b02a-2b6f-4d26-a6ea-30ab996687ee.jpg",
                     "jsonResultUrl":  "http://113.47.144.200:9005/ddtimage/res_7b486722-6cec-489b-a3c5-d6696c2a6c16.json",
                     "detectCount":  9,
                     "status":  "SUCCESS",
                     "errorMsg":  null,
                     "createTime":  "2026-04-08T11:39:47"
                 }
             ]
}
```

## GET /api/detection/record/tasks/summary

### 1. 对应接口
生成任务总结 PDF

### 2. 传入参数
```text
Query:
  taskId=59
Header:
  Authorization=Bearer <redacted-token>
```

### 3. 得到的结果
HTTP 0
```json
Exception calling "GetResult" with "0" argument(s): "A task was canceled."
```

## POST /api/detection/submit

### 1. 对应接口
提交检测任务

### 2. 传入参数
```text
{
  "accountId": 22709,
  "taskName": "api-test-rgb-single",
  "modeType": "RGB",
  "files": [
    {
      "fileName": "00001.jpg",
      "mediaType": "IMAGE",
      "rgbUrl": "http://113.47.144.200:9005/ddtimage/rgb/70ad885cec1047fca82facb5afc2f145_00001.jpg"
    }
  ]
}
```

### 3. 得到的结果
HTTP 200
```json
{
    "code":  200,
    "message":  "操作成功",
    "data":  "45cd0a3483114416bbead7db7a9629c7"
}
```

## GET /api/detection/result/{batchId}

### 1. 对应接口
查询新提交任务结果

### 2. 传入参数
```text
Path:
  batchId=45cd0a3483114416bbead7db7a9629c7
Header:
  Authorization=Bearer <redacted-token>
Source:
  from previous submit response
```

### 3. 得到的结果
HTTP 200
```json
{
    "code":  200,
    "message":  "操作成功",
    "data":  {
                 "status":  "FAILED",
                 "progress":  100,
                 "totalCount":  1,
                 "finishedCount":  1,
                 "fileResult":  null
             }
}
```

## POST /account/updatePassword

### 1. 对应接口
修改密码

### 2. 传入参数
```text
{
  "accountId": 22709,
  "oldPassword": "<redacted>",
  "newPassword": "<redacted>"
}
Header:
  Authorization=Bearer <redacted-token>
```

### 3. 得到的结果
HTTP 200
```json
{
    "code":  200,
    "message":  "操作成功",
    "data":  null
}
```

## POST /auth/login

### 1. 对应接口
修改密码后重新登录验证

### 2. 传入参数
```text
Content-Type: application/x-www-form-urlencoded
username=apitest01
password=<redacted-updated>
```

### 3. 得到的结果
HTTP 200
```json
{
    "code":  200,
    "data":  {
                 "accountId":  22709,
                 "avatarUrl":  "http://113.47.144.200:9005/ddtimage/834cf65d-58f6-484d-9fd2-db9b1e097f8a-avatar-test.txt?X-Amz-Algorithm=AWS4-HMAC-SHA256\u0026X-Amz-Credential=name%2F20260411%2Fus-east-1%2Fs3%2Faws4_request\u0026X-Amz-Date=20260411T030042Z\u0026X-Amz-Expires=604800\u0026X-Amz-SignedHeaders=host\u0026X-Amz-Signature=9b5fc7f8d3e2072a941e9f7fd46e3cf830a6c00039d89bae62ac209922cb4c65",
                 "email":  "apitest01@example.com",
                 "expire":  "2026-04-18 11:02:39.378",
                 "role":  1,
                 "token": "<redacted-token>",
                 "username":  "API Test"
             },
    "message":  "操作成功"
}
```

## POST /account/uploadAvatar

### 1. 对应接口
上传头像

### 2. 传入参数
```text
Multipart:
  accountId=22709
  file=README.md (uploaded as avatar-test.txt)
Header:
  Authorization=Bearer <redacted-token>
```

### 3. 得到的结果
HTTP 200
```json
{
    "code":  200,
    "message":  "头像上传成功",
    "data":  "http://113.47.144.200:9005/ddtimage/15d83ecc-46b4-443f-b13f-9fc1552e4f57-avatar-test.txt?X-Amz-Algorithm=AWS4-HMAC-SHA256\u0026X-Amz-Credential=name%2F20260411%2Fus-east-1%2Fs3%2Faws4_request\u0026X-Amz-Date=20260411T030239Z\u0026X-Amz-Expires=604800\u0026X-Amz-SignedHeaders=host\u0026X-Amz-Signature=e647ddcdd210fea619621ded0059abea3d03d38ac84de7ce68b6ef26fc1678cc"
}
```

## POST /auth/logout

### 1. 对应接口
退出登录

### 2. 传入参数
```text
Header:
  Authorization=Bearer <redacted-token>
```

### 3. 得到的结果
HTTP 200
```json
{
    "code":  200,
    "data":  null,
    "message":  "操作成功"
}
```
