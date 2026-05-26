#!/bin/bash

# 校园二手交易平台构建验证脚本

echo "=== 校园二手交易平台构建验证开始 ==="

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 日志函数
log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 检查文件完整性
check_files() {
    log_info "检查项目文件完整性..."

    local required_files=(
        "src/main/java/org/example/campussecondhandplatform/CampusSecondhandPlatformApplication.java"
        "src/main/resources/application.yml"
        "src/main/resources/application-dev.yml"
        "schema.sql"
        "redis.conf"
        "frontend/package.json"
        "frontend/vite.config.js"
        "frontend/src/main.js"
        "test/api.test.js"
        "test/frontend.test.js"
        "deploy.sh"
        "README.md"
    )

    local missing_files=()
    for file in "${required_files[@]}"; do
        if [ ! -f "$file" ]; then
            missing_files+=("$file")
        fi
    done

    if [ ${#missing_files[@]} -eq 0 ]; then
        log_info "✅ 所有必需文件都存在"
        return 0
    else
        log_error "❌ 缺少以下文件:"
        for file in "${missing_files[@]}"; do
            echo "  - $file"
        done
        return 1
    fi
}

# 检查数据库脚本
check_database_schema() {
    log_info "检查数据库脚本..."

    if [ ! -f "schema.sql" ]; then
        log_error "❌ schema.sql 文件不存在"
        return 1
    fi

    # 检查关键表是否存在
    local required_tables=(
        "CREATE TABLE users"
        "CREATE TABLE products"
        "CREATE TABLE orders"
        "CREATE TABLE categories"
        "CREATE TABLE chat_messages"
        "CREATE TABLE evaluations"
        "CREATE TABLE reports"
        "CREATE TABLE admins"
    )

    local missing_tables=()
    for table in "${required_tables[@]}"; do
        if ! grep -q "$table" schema.sql; then
            missing_tables+=("$table")
        fi
    done

    if [ ${#missing_tables[@]} -eq 0 ]; then
        log_info "✅ 数据库脚本完整"
        return 0
    else
        log_error "❌ 数据库脚本缺少以下表:"
        for table in "${missing_tables[@]}"; do
            echo "  - $table"
        done
        return 1
    fi
}

# 检查后端代码
check_backend_code() {
    log_info "检查后端代码..."

    local required_packages=(
        "controller"
        "service"
        "repository"
        "entity"
        "dto"
        "config"
        "util"
        "exception"
    )

    local missing_packages=()
    for pkg in "${required_packages[@]}"; do
        if [ ! -d "src/main/java/org/example/campussecondhandplatform/$pkg" ]; then
            missing_packages+=("$pkg")
        fi
    done

    if [ ${#missing_packages[@]} -eq 0 ]; then
        log_info "✅ 后端代码包结构完整"
    else
        log_error "❌ 缺少后端代码包:"
        for pkg in "${missing_packages[@]}"; do
            echo "  - $pkg"
        done
        return 1
    fi

    # 检查关键类文件
    local required_classes=(
        "controller/AuthController.java"
        "controller/ProductController.java"
        "controller/OrderController.java"
        "service/UserService.java"
        "service/ProductService.java"
        "service/RedisService.java"
        "repository/UserRepository.java"
        "repository/ProductRepository.java"
        "util/JwtUtil.java"
    )

    local missing_classes=()
    for class in "${required_classes[@]}"; do
        if [ ! -f "src/main/java/org/example/campussecondhandplatform/$class" ]; then
            missing_classes+=("$class")
        fi
    done

    if [ ${#missing_classes[@]} -eq 0 ]; then
        log_info "✅ 关键后端类文件完整"
        return 0
    else
        log_error "❌ 缺少后端类文件:"
        for class in "${missing_classes[@]}"; do
            echo "  - $class"
        done
        return 1
    fi
}

# 检查前端代码
check_frontend_code() {
    log_info "检查前端代码..."

    local required_dirs=(
        "frontend/src/api"
        "frontend/src/components"
        "frontend/src/router"
        "frontend/src/store"
        "frontend/src/views"
        "frontend/src/utils"
    )

    local missing_dirs=()
    for dir in "${required_dirs[@]}"; do
        if [ ! -d "$dir" ]; then
            missing_dirs+=("$dir")
        fi
    done

    if [ ${#missing_dirs[@]} -eq 0 ]; then
        log_info "✅ 前端目录结构完整"
    else
        log_error "❌ 缺少前端目录:"
        for dir in "${missing_dirs[@]}"; do
            echo "  - $dir"
        done
        return 1
    fi

    # 检查关键前端文件
    local required_files=(
        "frontend/src/main.js"
        "frontend/src/App.vue"
        "frontend/src/router/index.js"
        "frontend/src/store/user.js"
        "frontend/src/utils/request.js"
        "frontend/src/views/Home.vue"
        "frontend/src/views/Login.vue"
        "frontend/src/views/Register.vue"
        "frontend/src/components/ProductCard.vue"
    )

    local missing_files=()
    for file in "${required_files[@]}"; do
        if [ ! -f "$file" ]; then
            missing_files+=("$file")
        fi
    done

    if [ ${#missing_files[@]} -eq 0 ]; then
        log_info "✅ 关键前端文件完整"
        return 0
    else
        log_error "❌ 缺少前端文件:"
        for file in "${missing_files[@]}"; do
            echo "  - $file"
        done
        return 1
    fi
}

# 检查配置文件
check_config_files() {
    log_info "检查配置文件..."

    # 检查application.yml
    if [ -f "src/main/resources/application.yml" ]; then
        if grep -q "datasource" "src/main/resources/application.yml" && \
           grep -q "redis" "src/main/resources/application.yml" && \
           grep -q "jwt" "src/main/resources/application.yml"; then
            log_info "✅ application.yml 配置完整"
        else
            log_error "❌ application.yml 配置不完整"
            return 1
        fi
    else
        log_error "❌ application.yml 文件不存在"
        return 1
    fi

    # 检查Redis配置
    if [ -f "redis.conf" ]; then
        if grep -q "port 6379" "redis.conf" && \
           grep -q "maxmemory" "redis.conf"; then
            log_info "✅ Redis配置文件完整"
        else
            log_error "❌ Redis配置文件不完整"
            return 1
        fi
    else
        log_error "❌ redis.conf 文件不存在"
        return 1
    fi

    return 0
}

# 检查测试文件
check_test_files() {
    log_info "检查测试文件..."

    local required_tests=(
        "test/api.test.js"
        "test/frontend.test.js"
        "test/performance.test.js"
    )

    local missing_tests=()
    for test in "${required_tests[@]}"; do
        if [ ! -f "$test" ]; then
            missing_tests+=("$test")
        fi
    done

    if [ ${#missing_tests[@]} -eq 0 ]; then
        log_info "✅ 测试文件完整"
        return 0
    else
        log_error "❌ 缺少测试文件:"
        for test in "${missing_tests[@]}"; do
            echo "  - $test"
        done
        return 1
    fi
}

# 验证Maven配置
check_maven_config() {
    log_info "检查Maven配置..."

    if [ -f "pom.xml" ]; then
        # 检查关键依赖
        local required_deps=(
            "spring-boot-starter-web"
            "spring-boot-starter-data-jpa"
            "spring-boot-starter-data-redis"
            "spring-boot-starter-security"
            "mysql-connector-j"
            "jjwt-api"
            "lombok"
        )

        local missing_deps=()
        for dep in "${required_deps[@]}"; do
            if ! grep -q "$dep" pom.xml; then
                missing_deps+=("$dep")
            fi
        done

        if [ ${#missing_deps[@]} -eq 0 ]; then
            log_info "✅ Maven依赖配置完整"
            return 0
        else
            log_warn "⚠️ Maven依赖可能不完整:"
            for dep in "${missing_deps[@]}"; do
                echo "  - $dep"
            done
            return 0  # 警告而不是错误
        fi
    else
        log_error "❌ pom.xml 文件不存在"
        return 1
    fi
}

# 验证前端依赖
check_frontend_deps() {
    log_info "检查前端依赖..."

    if [ -f "frontend/package.json" ]; then
        # 检查关键依赖
        local required_deps=(
            "vue"
            "vue-router"
            "pinia"
            "element-plus"
            "axios"
        )

        # 这里简化检查，实际应该解析JSON
        if grep -q '"vue"' "frontend/package.json" && \
           grep -q '"vue-router"' "frontend/package.json" && \
           grep -q '"pinia"' "frontend/package.json" && \
           grep -q '"element-plus"' "frontend/package.json" && \
           grep -q '"axios"' "frontend/package.json"; then
            log_info "✅ 前端依赖配置完整"
            return 0
        else
            log_warn "⚠️ 前端依赖可能不完整"
            return 0  # 警告而不是错误
        fi
    else
        log_error "❌ frontend/package.json 文件不存在"
        return 1
    fi
}

# 生成构建报告
generate_report() {
    log_info "生成构建验证报告..."

    local overall_status=$1

    cat > build-report.md << EOF
# 校园二手交易平台构建验证报告

## 构建时间
$(date)

## 验证结果

### $(if [ $overall_status -eq 0 ]; then echo "✅ 所有检查通过"; else echo "❌ 部分检查未通过"; fi)

### 📁 项目结构
- 后端代码: $(if [ -d "src/main/java/org/example/campussecondhandplatform" ]; then echo "✅"; else echo "❌"; fi)
- 前端代码: $(if [ -d "frontend/src" ]; then echo "✅"; else echo "❌"; fi)
- 数据库脚本: $(if [ -f "schema.sql" ]; then echo "✅"; else echo "❌"; fi)
- 配置文件: $(if [ -f "src/main/resources/application.yml" ]; then echo "✅"; else echo "❌"; fi)
- 测试文件: $(if [ -d "test" ]; then echo "✅"; else echo "❌"; fi)

### 🚀 部署准备
- 环境检查脚本: $(if [ -f "deploy.sh" ]; then echo "✅"; else echo "❌"; fi)
- 构建验证脚本: $(if [ -f "build-and-verify.sh" ]; then echo "✅"; else echo "❌"; fi)
- 文档说明: $(if [ -f "README.md" ]; then echo "✅"; else echo "❌"; fi)

## 功能模块完整性

### 后端模块
$(if [ -f "src/main/java/org/example/campussecondhandplatform/controller/AuthController.java" ]; then echo "- ✅ 用户认证模块"; else echo "- ❌ 用户认证模块"; fi)
$(if [ -f "src/main/java/org/example/campussecondhandplatform/controller/ProductController.java" ]; then echo "- ✅ 商品管理模块"; else echo "- ❌ 商品管理模块"; fi)
$(if [ -f "src/main/java/org/example/campussecondhandplatform/controller/OrderController.java" ]; then echo "- ✅ 订单管理模块"; else echo "- ❌ 订单管理模块"; fi)
$(if [ -f "src/main/java/org/example/campussecondhandplatform/service/RedisService.java" ]; then echo "- ✅ Redis缓存模块"; else echo "- ❌ Redis缓存模块"; fi)
$(if [ -f "src/main/java/org/example/campussecondhandplatform/util/JwtUtil.java" ]; then echo "- ✅ JWT认证模块"; else echo "- ❌ JWT认证模块"; fi)

### 前端模块
$(if [ -f "frontend/src/views/Home.vue" ]; then echo "- ✅ 首页模块"; else echo "- ❌ 首页模块"; fi)
$(if [ -f "frontend/src/views/Login.vue" ]; then echo "- ✅ 登录注册模块"; else echo "- ❌ 登录注册模块"; fi)
$(if [ -f "frontend/src/views/ProductDetail.vue" ]; then echo "- ✅ 商品详情模块"; else echo "- ❌ 商品详情模块"; fi)
$(if [ -f "frontend/src/components/ProductCard.vue" ]; then echo "- ✅ 商品卡片组件"; else echo "- ❌ 商品卡片组件"; fi)
$(if [ -f "frontend/src/store/user.js" ]; then echo "- ✅ 用户状态管理"; else echo "- ❌ 用户状态管理"; fi)

## 技术特性验证

### 数据库设计
$(if grep -q "CREATE TABLE users" schema.sql; then echo "- ✅ 用户表"; else echo "- ❌ 用户表"; fi)
$(if grep -q "CREATE TABLE products" schema.sql; then echo "- ✅ 商品表"; else echo "- ❌ 商品表"; fi)
$(if grep -q "CREATE TABLE orders" schema.sql; then echo "- ✅ 订单表"; else echo "- ❌ 订单表"; fi)
$(if grep -q "CREATE TABLE chat_messages" schema.sql; then echo "- ✅ 聊天消息表"; else echo "- ❌ 聊天消息表"; fi)

### 缓存配置
$(if grep -q "maxmemory" redis.conf; then echo "- ✅ Redis内存配置"; else echo "- ❌ Redis内存配置"; fi)
$(if grep -q "appendonly" redis.conf; then echo "- ✅ Redis持久化配置"; else echo "- ❌ Redis持久化配置"; fi)

## 下一步操作

$(if [ $overall_status -eq 0 ]; then
cat << STEPS
✅ 项目构建验证通过！可以开始部署：

1. 运行部署脚本: ./deploy.sh --all
2. 访问前端页面: http://localhost:3000
3. 访问后端API: http://localhost:8080

详细部署说明请参考 README.md 文件。
STEPS
else
cat << STEPS
❌ 项目构建验证未完全通过，请修复以下问题：

1. 检查并修复缺失的文件
2. 重新运行验证脚本: ./build-and-verify.sh
3. 确认所有检查项通过后进行部署

如需帮助，请参考 README.md 中的故障排除部分。
STEPS
fi

EOF

    log_info "构建验证报告已生成: build-report.md"
}

# 主函数
main() {
    log_info "开始校园二手交易平台构建验证..."

    local error_count=0

    # 执行所有检查
    check_files || ((error_count++))
    check_database_schema || ((error_count++))
    check_backend_code || ((error_count++))
    check_frontend_code || ((error_count++))
    check_config_files || ((error_count++))
    check_test_files || ((error_count++))
    check_maven_config || ((error_count++))
    check_frontend_deps || ((error_count++))

    # 生成报告
    generate_report $error_count

    if [ $error_count -eq 0 ]; then
        log_info "🎉 校园二手交易平台构建验证全部通过！"
        log_info "项目已准备好部署，详细信息请查看 build-report.md"
        return 0
    else
        log_error "❌ 构建验证发现 $error_count 个问题，请修复后重试"
        log_error "详细信息请查看 build-report.md"
        return 1
    fi
}

# 执行主函数
main "$@"

echo "=== 校园二手交易平台构建验证完成 ==="