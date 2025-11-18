package com.alibaba.ai.weather.agent;

/**
 * Agent状态类
 * 用于表示Weather Agent的运行状态
 */
public class AgentStatus {
    
    private boolean active;
    private int toolCount;
    private int contextSize;
    private String mcpServerStatus;
    
    public AgentStatus() {
    }
    
    public AgentStatus(boolean active, int toolCount, int contextSize, String mcpServerStatus) {
        this.active = active;
        this.toolCount = toolCount;
        this.contextSize = contextSize;
        this.mcpServerStatus = mcpServerStatus;
    }
    
    public boolean isActive() {
        return active;
    }
    
    public void setActive(boolean active) {
        this.active = active;
    }
    
    public int getToolCount() {
        return toolCount;
    }
    
    public void setToolCount(int toolCount) {
        this.toolCount = toolCount;
    }
    
    public int getContextSize() {
        return contextSize;
    }
    
    public void setContextSize(int contextSize) {
        this.contextSize = contextSize;
    }
    
    public String getMcpServerStatus() {
        return mcpServerStatus;
    }
    
    public void setMcpServerStatus(String mcpServerStatus) {
        this.mcpServerStatus = mcpServerStatus;
    }
    
    @Override
    public String toString() {
        return "AgentStatus{" +
                "active=" + active +
                ", toolCount=" + toolCount +
                ", contextSize=" + contextSize +
                ", mcpServerStatus='" + mcpServerStatus + '\'' +
                '}';
    }
}