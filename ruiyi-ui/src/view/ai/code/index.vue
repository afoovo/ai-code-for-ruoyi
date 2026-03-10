<template>
  <div class="app-container ai-code-container">
    <el-row :gutter="20" class="full-height">
      <!-- 左侧会话列表 -->
      <el-col :span="6" class="session-panel">
        <div class="session-header">
          <span class="title">会话列表</span>
          <el-button type="primary" size="mini" icon="el-icon-plus" @click="handleNewSession">新建会话</el-button>
        </div>
        <div class="session-list">
          <div
            v-for="session in sessionList"
            :key="session.sessionId"
            :class="['session-item', { active: currentSession && currentSession.sessionId === session.sessionId }]"
            @click="selectSession(session)"
          >
            <div class="session-title">{{ session.title || '未命名会话' }}</div>
            <div class="session-time">{{ parseTime(session.lastAccessTime, '{m}-{d} {h}:{i}') }}</div>
            <el-dropdown trigger="click" @command="handleSessionCommand">
              <span class="session-action" @click.stop>
                <i class="el-icon-more"></i>
              </span>
              <el-dropdown-menu slot="dropdown">
                <el-dropdown-item :command="{ type: 'rename', session }">重命名</el-dropdown-item>
                <el-dropdown-item :command="{ type: 'delete', session }">删除</el-dropdown-item>
              </el-dropdown-menu>
            </el-dropdown>
          </div>
          <el-empty v-if="sessionList.length === 0" description="暂无会话" :image-size="80"></el-empty>
        </div>
      </el-col>

      <!-- 右侧聊天和代码区域 -->
      <el-col :span="18" class="chat-panel">
        <template v-if="currentSession">
          <!-- 聊天消息区域 -->
          <div class="chat-messages" ref="messagesContainer">
            <div
              v-for="(msg, index) in messages"
              :key="index"
              :class="['message', msg.role]"
            >
              <div class="message-avatar">
                <i :class="msg.role === 'user' ? 'el-icon-user' : 'el-icon-cpu'"></i>
              </div>
              <div class="message-content">
                <div class="message-text" v-html="formatMessage(msg.content)"></div>
                <div v-if="msg.code" class="message-code">
                  <div class="code-header">
                    <span>{{ msg.filePath || '生成的代码' }}</span>
                    <el-button type="text" size="mini" @click="copyCode(msg.code)">复制代码</el-button>
                    <el-button type="text" size="mini" @click="applyCode(msg)">应用代码</el-button>
                  </div>
                  <pre><code>{{ msg.code }}</code></pre>
                </div>
              </div>
            </div>
            <div v-if="loading" class="message assistant loading">
              <div class="message-avatar">
                <i class="el-icon-cpu"></i>
              </div>
              <div class="message-content">
                <div class="loading-dots">
                  <span></span><span></span><span></span>
                </div>
              </div>
            </div>
          </div>

          <!-- 输入区域 -->
          <div class="chat-input">
            <el-input
              v-model="userInput"
              type="textarea"
              :rows="3"
              placeholder="输入您的问题或代码需求，例如：帮我创建一个用户管理的 CRUD 接口..."
              @keydown.enter.ctrl="sendMessage"
            />
            <div class="input-actions">
              <div class="input-tips">
                <span>Ctrl + Enter 发送</span>
              </div>
              <el-button type="primary" :loading="loading" @click="sendMessage">发送</el-button>
            </div>
          </div>
        </template>

        <template v-else>
          <div class="empty-chat">
            <i class="el-icon-chat-dot-round"></i>
            <h3>AI 代码生成助手</h3>
            <p>选择或新建一个会话开始使用</p>
            <div class="quick-actions">
              <el-button @click="quickStart('generate')">生成 CRUD 代码</el-button>
              <el-button @click="quickStart('fix')">修复代码缺陷</el-button>
              <el-button @click="quickStart('optimize')">优化代码</el-button>
              <el-button @click="quickStart('explain')">解释代码</el-button>
            </div>
          </div>
        </template>
      </el-col>
    </el-row>

    <!-- 重命名会话对话框 -->
    <el-dialog title="重命名会话" :visible.sync="renameDialogVisible" width="400px">
      <el-input v-model="renameTitle" placeholder="请输入会话名称"></el-input>
      <span slot="footer">
        <el-button @click="renameDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmRename">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { getMySessions, getSession, addSession, updateSession, delSession, chat, applyCode as applyCodeApi } from '@/api/ai/code'
import { parseTime } from '@/utils/ruoyi'

export default {
  name: 'AiCode',
  data() {
    return {
      sessionList: [],
      currentSession: null,
      messages: [],
      userInput: '',
      loading: false,
      renameDialogVisible: false,
      renameTitle: '',
      renameSession: null
    }
  },
  created() {
    this.loadSessions()
  },
  methods: {
    parseTime,
    async loadSessions() {
      try {
        const res = await getMySessions()
        this.sessionList = res.data || []
        if (this.sessionList.length > 0) {
          this.selectSession(this.sessionList[0])
        }
      } catch (error) {
        console.error('加载会话失败:', error)
      }
    },
    async selectSession(session) {
      this.currentSession = session
      if (session.content) {
        try {
          this.messages = JSON.parse(session.content)
        } catch {
          this.messages = []
        }
      } else {
        this.messages = []
      }
      this.$nextTick(() => {
        this.scrollToBottom()
      })
    },
    handleNewSession() {
      this.currentSession = null
      this.messages = []
      this.userInput = ''
    },
    handleSessionCommand(command) {
      if (command.type === 'rename') {
        this.renameSession = command.session
        this.renameTitle = command.session.title || ''
        this.renameDialogVisible = true
      } else if (command.type === 'delete') {
        this.$confirm('确定要删除该会话吗？', '提示', {
          type: 'warning'
        }).then(async () => {
          await delSession(command.session.sessionId)
          this.$message.success('删除成功')
          this.loadSessions()
        }).catch(() => {})
      }
    },
    async confirmRename() {
      if (!this.renameTitle.trim()) {
        this.$message.warning('请输入会话名称')
        return
      }
      await updateSession({
        sessionId: this.renameSession.sessionId,
        title: this.renameTitle
      })
      this.renameDialogVisible = false
      this.loadSessions()
    },
    async sendMessage() {
      if (!this.userInput.trim()) {
        return
      }

      if (!this.currentSession) {
        try {
          const res = await addSession({
            title: this.userInput.substring(0, 30) + (this.userInput.length > 30 ? '...' : '')
          })
          this.currentSession = res.data
          this.sessionList.unshift(this.currentSession)
        } catch (error) {
          this.$message.error('创建会话失败')
          return
        }
      }

      const prompt = this.userInput
      this.userInput = ''

      this.messages.push({
        role: 'user',
        content: prompt
      })
      this.scrollToBottom()

      this.loading = true
      try {
        const res = await chat({
          sessionId: this.currentSession.sessionId,
          prompt: prompt
        })

        this.messages.push({
          role: 'assistant',
          content: res.data.response,
          code: res.data.codeContent,
          filePath: res.data.filePath
        })

        await updateSession({
          sessionId: this.currentSession.sessionId,
          content: JSON.stringify(this.messages)
        })

        this.scrollToBottom()
      } catch (error) {
        this.$message.error('请求失败: ' + (error.message || '未知错误'))
      } finally {
        this.loading = false
      }
    },
    async quickStart(type) {
      const prompts = {
        generate: '请帮我生成一个用户管理的 CRUD 接口，包含：\n1. 用户实体类\n2. Controller 控制器\n3. Service 服务层\n4. Mapper 数据访问层',
        fix: '请描述您需要修复的代码问题，我将帮您分析和修复代码缺陷。',
        optimize: '请提供您需要优化的代码，我将帮您进行性能优化和代码重构。',
        explain: '请提供您需要解释的代码，我将为您详细分析代码逻辑和功能。'
      }
      this.userInput = prompts[type] || ''
      // 自动创建会话并发送消息
      await this.sendMessage()
    },
    formatMessage(content) {
      if (!content) return ''
      return content
        .replace(/```(\w+)?\n([\s\S]*?)```/g, '<pre><code class="language-$1">$2</code></pre>')
        .replace(/`([^`]+)`/g, '<code>$1</code>')
        .replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>')
        .replace(/\n/g, '<br>')
    },
    copyCode(code) {
      navigator.clipboard.writeText(code).then(() => {
        this.$message.success('代码已复制到剪贴板')
      }).catch(() => {
        this.$message.error('复制失败')
      })
    },
    async applyCode(msg) {
      try {
        await applyCodeApi({
          filePath: msg.filePath,
          codeContent: msg.code
        })
        this.$message.success('代码已应用')
      } catch (error) {
        this.$message.error('应用失败: ' + (error.message || '未知错误'))
      }
    },
    scrollToBottom() {
      this.$nextTick(() => {
        const container = this.$refs.messagesContainer
        if (container) {
          container.scrollTop = container.scrollHeight
        }
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.ai-code-container {
  height: calc(100vh - 180px);
  padding: 0;

  .full-height {
    height: 100%;
  }

  .session-panel {
    height: 100%;
    background: #fff;
    border-right: 1px solid #e4e7ed;
    display: flex;
    flex-direction: column;

    .session-header {
      padding: 15px;
      display: flex;
      justify-content: space-between;
      align-items: center;
      border-bottom: 1px solid #e4e7ed;

      .title {
        font-weight: bold;
        font-size: 16px;
      }
    }

    .session-list {
      flex: 1;
      overflow-y: auto;

      .session-item {
        padding: 12px 15px;
        cursor: pointer;
        border-bottom: 1px solid #f0f0f0;
        display: flex;
        flex-wrap: wrap;
        align-items: center;
        position: relative;

        &:hover, &.active {
          background: #f5f7fa;
        }

        .session-title {
          flex: 1;
          font-size: 14px;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }

        .session-time {
          font-size: 12px;
          color: #909399;
          width: 100%;
          margin-top: 5px;
        }

        .session-action {
          padding: 5px;
          display: none;
        }

        &:hover .session-action {
          display: block;
        }
      }
    }
  }

  .chat-panel {
    height: 100%;
    background: #fff;
    display: flex;
    flex-direction: column;

    .chat-messages {
      flex: 1;
      overflow-y: auto;
      padding: 20px;

      .message {
        display: flex;
        margin-bottom: 20px;

        &.user {
          flex-direction: row-reverse;

          .message-content {
            background: #409eff;
            color: #fff;
            border-radius: 12px 12px 0 12px;
          }
        }

        &.assistant {
          .message-content {
            background: #f5f7fa;
            border-radius: 12px 12px 12px 0;
          }
        }

        .message-avatar {
          width: 36px;
          height: 36px;
          border-radius: 50%;
          background: #e4e7ed;
          display: flex;
          align-items: center;
          justify-content: center;
          margin: 0 10px;
          font-size: 18px;
        }

        .message-content {
          max-width: 70%;
          padding: 12px 16px;

          .message-text {
            line-height: 1.6;
          }

          .message-code {
            margin-top: 10px;
            background: #282c34;
            border-radius: 6px;
            overflow: hidden;

            .code-header {
              background: #21252b;
              padding: 8px 12px;
              display: flex;
              justify-content: space-between;
              align-items: center;
              color: #abb2bf;
              font-size: 12px;
            }

            pre {
              margin: 0;
              padding: 12px;
              color: #abb2bf;
              font-size: 13px;
              overflow-x: auto;
            }
          }
        }

        &.loading {
          .message-content {
            padding: 16px 24px;
          }

          .loading-dots {
            display: flex;
            gap: 4px;

            span {
              width: 8px;
              height: 8px;
              background: #909399;
              border-radius: 50%;
              animation: bounce 1.4s infinite ease-in-out both;

              &:nth-child(1) { animation-delay: -0.32s; }
              &:nth-child(2) { animation-delay: -0.16s; }
            }
          }
        }
      }
    }

    .chat-input {
      border-top: 1px solid #e4e7ed;
      padding: 15px;

      .input-actions {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-top: 10px;

        .input-tips {
          font-size: 12px;
          color: #909399;
        }
      }
    }

    .empty-chat {
      flex: 1;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      color: #909399;

      i {
        font-size: 80px;
        margin-bottom: 20px;
      }

      h3 {
        margin-bottom: 10px;
        color: #303133;
      }

      .quick-actions {
        margin-top: 30px;
        display: flex;
        gap: 10px;
      }
    }
  }
}

@keyframes bounce {
  0%, 80%, 100% { transform: scale(0); }
  40% { transform: scale(1); }
}
</style>
