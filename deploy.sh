#!/bin/bash

# 校园二手交易平台部署脚本

echo "=== 校园二手交易平台部署开始 ==="

# 环境检查
check_environment() {
    echo "检查环境..."

    # 检查Java
    if ! command -v java &> /dev/null; then
        echo "错误: Java未安装，请先安装JDK 17+版本"
        exit 1
    fi

    # 检查MySQL
    if ! command -v mysql &> /dev/null; then
        echo "警告: MySQL客户端未安装，请确保MySQL服务器已启动"
    fi

    # 检查Redis
    if ! command -v redis-cli &> /dev/null; then
        echo "警告: Redis客户端未安装，请确保Redis服务器已启动"
    fi

    # 检查Node.js
    if ! command -v node &> /dev/null; then
        echo "警告: Node.js未安装，前端构建可能失败"
    fi

    echo "环境检查完成"
}

# 数据库初始化
init_database() {
    echo "初始化数据库..."

    # 创建数据库
    mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS campus_secondhand_platform CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

    # 执行建表脚本
    mysql -u root -p campus_secondhand_platform < schema.sql

    echo "数据库初始化完成"
}

# 后端构建
build_backend() {
    echo "构建后端应用..."

    # 使用Maven构建
    ./mvnw clean package -DskipTests

    if [ $? -ne 0 ]; then
        echo "后端构建失败"
        exit 1
    fi

    echo "后端构建完成"
}

# 前端构建
build_frontend() {
    echo "构建前端应用..."

    cd frontend

    # 安装依赖
    npm install

    # 构建生产版本
    npm run build

    cd ..

    echo "前端构建完成"
}

# 启动服务
start_services() {
    echo "启动服务..."

    # 启动Redis
    echo "启动Redis服务..."
    redis-server redis.conf &

    # 等待Redis启动
    sleep 3

    # 启动Spring Boot应用
    echo "启动Spring Boot应用..."
    java -jar target/campus-secondhand-platform-*.jar &

    # 等待应用启动
    sleep 10

    echo "服务启动完成"
    echo "应用访问地址: http://localhost:8080"
    echo "前端访问地址: http://localhost:3000"
}

# 停止服务
stop_services() {
    echo "停止服务..."

    # 停止Spring Boot应用
    pkill -f "campus-secondhand-platform"

    # 停止Redis
    pkill redis-server

    echo "服务已停止"
}

# 运行测试
run_tests() {
    echo "运行测试..."

    # 后端测试
    echo "运行后端API测试..."
    ./mvnw test

    # 前端测试
    echo "运行前端测试..."
    cd frontend
    npm test
    cd ..

    echo "测试完成"
}

# 性能测试
run_performance_tests() {
    echo "运行性能测试..."

    # 确保服务已启动
    if ! pgrep -f "campus-secondhand-platform" > /dev/null; then
        echo "请先启动服务再运行性能测试"
        return 1
    fi

    # 运行性能测试
    cd test
    npm install autocannon
    node performance.test.js
    cd ..

    echo "性能测试完成"
}

# 显示帮助信息
show_help() {
    echo "用法: $0 [选项]"
    echo ""
    echo "选项:"
    echo "  --check-env        检查环境"
    echo "  --init-db          初始化数据库"
    echo "  --build-backend    构建后端"
    echo "  --build-frontend   构建前端"
    echo "  --start            启动服务"
    echo "  --stop             停止服务"
    echo "  --restart          重启服务"
    echo "  --test             运行测试"
    echo "  --perf-test        运行性能测试"
    echo "  --all              执行完整部署流程"
    echo "  --help             显示此帮助信息"
}

# 主函数
main() {
    case "$1" in
        --check-env)
            check_environment
            ;;
        --init-db)
            init_database
            ;;
        --build-backend)
            build_backend
            ;;
        --build-frontend)
            build_frontend
            ;;
        --start)
            start_services
            ;;
        --stop)
            stop_services
            ;;
        --restart)
            stop_services
            sleep 2
            start_services
            ;;
        --test)
            run_tests
            ;;
        --perf-test)
            run_performance_tests
            ;;
        --all)
            check_environment
            init_database
            build_backend
            build_frontend
            start_services
            ;;
        --help|-h)
            show_help
            ;;
        *)
            echo "错误: 未知选项 '$1'"
            echo "使用 --help 查看帮助信息"
            exit 1
            ;;
    esac
}

# 执行主函数
main "$@"

echo "=== 校园二手交易平台部署完成 ==="