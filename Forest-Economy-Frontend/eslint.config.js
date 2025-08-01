// eslint.config.js

import { defineConfig, globalIgnores } from 'eslint/config'
import globals from 'globals'
import js from '@eslint/js'
import pluginVue from 'eslint-plugin-vue'
import pluginVitest from '@vitest/eslint-plugin'
// 1. 移除老的 prettier 配置导入
// import skipFormatting from '@vue/eslint-config-prettier/skip-formatting'
// 2. 导入新的 prettier 插件
import pluginPrettier from 'eslint-plugin-prettier'

export default defineConfig([
  {
    name: 'app/files-to-lint',
    files: ['**/*.{js,mjs,jsx,vue}'],
  },

  globalIgnores(['**/dist/**', '**/dist-ssr/**', '**/coverage/**']),

  {
    languageOptions: {
      globals: {
        ...globals.browser,
      },
    },
  },

  js.configs.recommended,
  ...pluginVue.configs['flat/essential'],

  {
    // 1. 指定这个配置块只对所有名为 index.vue 的文件生效
    files: ['**/index.vue'],
    // 2. 在这里专门为这些文件关闭那条规则
    rules: {
      'vue/multi-word-component-names': 'off',
    },
  },

  {
    ...pluginVitest.configs.recommended,
    files: ['src/**/__tests__/*'],
  },

  // 3. 添加 pluginPrettier 的推荐配置
  // 这个配置会把 Prettier 规则作为 ESLint 规则来运行
  // 它必须在最后，以确保它能覆盖其他配置中的格式化规则
  {
    plugins: {
      prettier: pluginPrettier,
    },
    rules: {
      ...pluginPrettier.configs.recommended.rules,
      'prettier/prettier': 'warn', // 将格式问题报告为警告，而不是错误
    },
  },

  // 4. 确保老的 skipFormatting 已被移除
  // skipFormatting,
])
