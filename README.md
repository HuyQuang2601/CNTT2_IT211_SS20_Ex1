# Employee Management System - JWT Security Module

## Tong quan

Module bao mat duoc xay dung theo kien truc monolithic voi Spring Boot, Spring Security va Spring Data JPA. He thong su dung JWT stateless ket hop Access Token va Refresh Token, dong thoi luu trang thai token trong bang `tokens` de co the thu hoi token truoc khi JWT het han.

Tai khoan mau duoc tao khi chay ung dung:

- Username: `admin`
- Password: `admin123`
- Roles: `ROLE_ADMIN`, `ROLE_USER`

## API chinh

- `POST /api/auth/login`: xac thuc username/password, sinh Access Token va Refresh Token, luu ca hai token vao database voi `revoked=false`, `expired=false`.
- `POST /api/auth/refresh`: nhan Refresh Token, kiem tra chu ky JWT va trang thai trong bang `tokens`, sau do sinh Access Token moi.
- `POST /api/auth/logout`: thu hoi toan bo token con hieu luc cua nhan vien hien tai bang cach cap nhat `revoked=true`, `expired=true`, khong xoa cung du lieu.
- `GET /api/employees/me`: API nghiep vu mau, bat buoc gui Access Token trong header `Authorization: Bearer <token>`.

## Bao cao tich hop

Access Token va Refresh Token khac nhau ve muc dich va vong doi. Access Token co thoi gian song ngan, dung de truy cap truc tiep vao API nghiep vu, nen duoc gui kem moi request qua header `Authorization`. Payload cua Access Token co roles cua nhan vien de Spring Security phan quyen nhanh; trong code, viec trich xuat roles duoc thuc hien bang Java Stream API. Refresh Token co thoi gian song dai hon, chi dung de xin Access Token moi khi Access Token het han, khong nen gui trong moi request nghiep vu.

Ve luu tru phia client, Access Token co the luu tam thoi trong memory hoac noi co vong doi ngan. Refresh Token can duoc bao ve chat hon vi neu bi lo, ke tan cong co the xin Access Token moi trong nhieu ngay. Voi ung dung web, cach an toan hon la luu Refresh Token trong HttpOnly Secure Cookie; voi mobile, nen luu trong secure storage cua he dieu hanh.

Rui ro khi lo Access Token la ke tan cong co the goi API cho den khi token het han. He thong giam rui ro bang cach dat thoi gian song ngan va bat buoc filter truy van bang `tokens`; khi logout hoac can cuong che thu hoi, token duoc danh dau `revoked=true`, nen Access Token cu se bi tu choi du chua het han tren chuoi JWT. Rui ro khi lo Refresh Token nghiem trong hon vi co the tao nhieu Access Token moi. Thiet ke bang `tokens` giup server thu hoi Refresh Token bang co `revoked` va danh dau `expired`, dong thoi giu lai du lieu token cho audit log thay vi hard delete.

## Cau hinh database

Mac dinh ung dung dung MySQL:

```properties
DB_URL=jdbc:mysql://localhost:3306/employee_management?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
DB_USERNAME=root
DB_PASSWORD=
JWT_SECRET=change-me-to-a-very-long-secret-key-at-least-64-characters-for-hs256
```

Khi chay test, project dung H2 in-memory de khong phu thuoc database ngoai.
