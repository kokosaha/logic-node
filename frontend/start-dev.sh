#!/bin/bash

# 前端开发服务器启动脚本
# 使用完整路径的npm命令

# 设置Node.js路径
export NODE_PATH="/opt/homebrew/Cellar/node@20/20.19.6"
export PATH="$NODE_PATH/bin:$PATH"

# 显示版本信息
echo "========================================="
echo "前端开发服务器启动"
echo "========================================="
echo "Node版本: $(node --version)"
echo "npm版本: $(npm --version)"
echo "工作目录: $(pwd)"
echo "========================================="
echo ""

# 检查是否需要安装依赖
if [ ! -d "node_modules" ]; then
    echo "📦 检测到node_modules不存在，开始安装依赖..."
    npm install
    echo ""
fi

# 启动开发服务器
echo "🚀 启动Vite开发服务器..."
echo "前端将运行在: http://localhost:3000"
echo "API代理到: http://localhost:8080"
echo ""
npm run dev
