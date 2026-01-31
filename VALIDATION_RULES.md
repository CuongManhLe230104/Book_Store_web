# Validation và Business Rules

## Các Điều Kiện và Ngoại Lệ Đã Implement

### 1. Xóa Danh Mục (Category)
**Điều kiện:** Không thể xóa danh mục nếu còn sản phẩm thuộc danh mục đó

**Thông báo lỗi:**
```
Không thể xóa danh mục này vì còn {số lượng} sản phẩm đang thuộc danh mục này. 
Vui lòng xóa hoặc chuyển các sản phẩm sang danh mục khác trước.
```

**Kiểm tra:** `CategoryService.deleteCategory()` kiểm tra `bookRepository.countByCategoryId(id)`

---

### 2. Xóa Sản Phẩm (Book)
**Điều kiện 1:** Không thể xóa sản phẩm nếu đang có trong giỏ hàng của khách

**Thông báo lỗi:**
```
Không thể xóa sách này vì đang có {số lượng} mục trong giỏ hàng của khách. 
Vui lòng đợi khách hàng xóa khỏi giỏ hoặc hoàn tất đơn hàng.
```

**Điều kiện 2:** Không thể xóa sản phẩm nếu đã có trong đơn hàng

**Thông báo lỗi:**
```
Không thể xóa sách này vì đã có {số lượng} đơn hàng chứa sản phẩm này. 
Sách này đã được bán nên không thể xóa để đảm bảo tính toàn vẹn dữ liệu lịch sử đơn hàng.
```

**Kiểm tra:** `BookService.deleteBook()` kiểm tra:
- `cartItemRepository.countByBookId(id)`
- `orderItemRepository.countByBookId(id)`

---

### 3. Xóa Người Dùng (User)
**Điều kiện:** Không thể xóa user nếu đã có đơn hàng

**Thông báo lỗi:**
```
Không thể xóa người dùng này vì đã có {số lượng} đơn hàng. 
Để đảm bảo tính toàn vẹn dữ liệu, bạn có thể vô hiệu hóa tài khoản thay vì xóa.
```

**Giải pháp thay thế:** Sử dụng chức năng "Toggle Status" để vô hiệu hóa tài khoản

**Kiểm tra:** `UserService.deleteUser()` kiểm tra `orderRepository.countByUserId(id)`

---

### 4. Cập Nhật Trạng Thái Đơn Hàng
**Điều kiện:** Chỉ cho phép chuyển trạng thái theo quy trình hợp lệ

**Quy trình hợp lệ:**
```
PENDING → CONFIRMED hoặc CANCELLED
CONFIRMED → PROCESSING hoặc CANCELLED
PROCESSING → SHIPPING hoặc CANCELLED
SHIPPING → DELIVERED hoặc CANCELLED
DELIVERED → (không thể thay đổi)
CANCELLED → (không thể thay đổi)
```

**Thông báo lỗi:**
```
Không thể chuyển trạng thái từ {current} sang {new}. 
Vui lòng kiểm tra lại quy trình xử lý đơn hàng.
```

**Kiểm tra:** `OrderService.updateOrderStatus()` kiểm tra `isValidStatusTransition()`

---

### 5. Hủy Đơn Hàng
**Điều kiện:** Chỉ có thể hủy đơn hàng khi ở trạng thái PENDING hoặc CONFIRMED

**Thông báo lỗi theo trường hợp:**

1. Đơn đã hủy trước đó:
```
Đơn hàng này đã được hủy trước đó
```

2. Đơn đã giao:
```
Không thể hủy đơn hàng đã giao thành công
```

3. Trạng thái không cho phép hủy:
```
Không thể hủy đơn hàng ở trạng thái {status}. 
Đơn hàng chỉ có thể hủy khi ở trạng thái PENDING hoặc CONFIRMED.
```

**Kiểm tra:** `OrderService.cancelOrder()` kiểm tra trạng thái hiện tại

---

## Custom Exceptions

### 1. ResourceNotFoundException
- **HTTP Status:** 404 NOT FOUND
- **Sử dụng khi:** Không tìm thấy resource (Book, Category, User, Order)

### 2. ResourceInUseException
- **HTTP Status:** 409 CONFLICT
- **Sử dụng khi:** Resource đang được sử dụng và không thể xóa

### 3. InvalidOperationException
- **HTTP Status:** 400 BAD REQUEST
- **Sử dụng khi:** Thao tác không hợp lệ (ví dụ: chuyển trạng thái sai quy trình)

---

## Global Exception Handler

`GlobalExceptionHandler` tự động xử lý tất cả exceptions và trả về JSON response thống nhất:

```json
{
  "error": "RESOURCE_IN_USE",
  "message": "Không thể xóa danh mục này vì còn 5 sản phẩm..."
}
```

---

## Frontend Error Handling

Tất cả các hàm JavaScript trong `dashboard.html` đã được cập nhật để:
1. Hiển thị thông báo tiếng Việt
2. Xử lý và hiển thị error message từ server
3. Confirm trước khi thực hiện action nguy hiểm

**Ví dụ:**
```javascript
async function deleteCategory(id) {
    if (confirm('Bạn có chắc chắn muốn xóa danh mục này?')) {
        try {
            const response = await fetch(`/api/categories/${id}`, {method: 'DELETE'});
            if (response.ok) {
                alert('Xóa danh mục thành công!');
                location.reload();
            } else {
                const errorData = await response.json();
                alert(errorData.message || 'Không thể xóa danh mục');
            }
        } catch (error) {
            alert('Lỗi khi xóa danh mục: ' + error.message);
        }
    }
}
```

---

## Testing

### Test Case 1: Xóa Category có Books
1. Tạo 1 category "Test Category"
2. Thêm 2-3 books vào category này
3. Thử xóa category
4. **Kết quả mong đợi:** Hiển thị thông báo "Không thể xóa danh mục này vì còn X sản phẩm..."

### Test Case 2: Xóa Book trong Cart
1. Thêm 1 book vào giỏ hàng
2. Với tài khoản admin, thử xóa book đó
3. **Kết quả mong đợi:** Hiển thị thông báo "Không thể xóa sách này vì đang có trong giỏ hàng..."

### Test Case 3: Xóa Book đã Order
1. Tạo order với 1 book
2. Thử xóa book đó
3. **Kết quả mong đợi:** Hiển thị thông báo "Không thể xóa sách này vì đã có X đơn hàng..."

### Test Case 4: Xóa User có Orders
1. Tạo user và đặt hàng
2. Thử xóa user
3. **Kết quả mong đợi:** Hiển thị thông báo "Không thể xóa người dùng này vì đã có X đơn hàng..."

### Test Case 5: Chuyển Status Order Sai Quy Trình
1. Tạo order (status PENDING)
2. Thử chuyển trực tiếp sang DELIVERED (bỏ qua CONFIRMED, PROCESSING, SHIPPING)
3. **Kết quả mong đợi:** Hiển thị thông báo "Không thể chuyển trạng thái từ PENDING sang DELIVERED..."

### Test Case 6: Hủy Order Đã Giao
1. Tạo order và chuyển status đến DELIVERED
2. Thử hủy order
3. **Kết quả mong đợi:** Hiển thị thông báo "Không thể hủy đơn hàng đã giao thành công"

---

## Database Modifications

Đã thêm các methods trong Repository:

### IBookRepository
```java
long countByCategoryId(Long categoryId);
```

### ICartItemRepository
```java
long countByBookId(Long bookId);
```

### IOrderItemRepository
```java
long countByBookId(Long bookId);
```

### IOrderRepository
```java
long countByUserId(Long userId);
```

---

## Files Modified

1. **Exception Classes (NEW):**
   - `ResourceNotFoundException.java`
   - `ResourceInUseException.java`
   - `InvalidOperationException.java`
   - `GlobalExceptionHandler.java`

2. **Services:**
   - `CategoryService.java` - Added book count validation
   - `BookService.java` - Added cart/order item validation
   - `UserService.java` - Added order count validation
   - `OrderService.java` - Added status transition validation

3. **Repositories:**
   - `IBookRepository.java` - Added countByCategoryId
   - `ICartItemRepository.java` - Added countByBookId
   - `IOrderItemRepository.java` - Added countByBookId
   - `IOrderRepository.java` - Added countByUserId

4. **Frontend:**
   - `dashboard.html` - Updated delete functions with better error handling
