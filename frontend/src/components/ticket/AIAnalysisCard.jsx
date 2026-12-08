import React from 'react';
import { Sparkles, RefreshCw, Copy, Check, AlertTriangle } from 'lucide-react';
import { SentimentBadge, PriorityBadge, CategoryBadge } from '../common/Badges';

export const AIAnalysisCard = ({
  analysis,
  loading,
  onAnalyze,
  onApplyResponse,
  canAnalyze = false,
}) => {
  const [copied, setCopied] = React.useState(false);

  const handleCopy = () => {
    if (analysis?.suggestedResponse) {
      navigator.clipboard.writeText(analysis.suggestedResponse);
      setCopied(true);
      setTimeout(() => setCopied(false), 2000);
    }
  };

  if (!analysis) {
    return (
      <div className="ai-panel" style={{ textAlign: 'center', padding: '2.5rem 1.5rem' }}>
        <div style={{
          width: '50px',
          height: '50px',
          borderRadius: '50%',
          backgroundColor: '#ede9fe',
          color: '#6d28d9',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          margin: '0 auto 1rem'
        }}>
          <Sparkles size={26} />
        </div>
        <h3 style={{ fontSize: '1.15rem', fontWeight: 700, marginBottom: '0.5rem', color: '#1e1b4b' }}>
          AI Intelligence Analysis
        </h3>
        <p style={{ color: 'var(--text-secondary)', fontSize: '0.9rem', maxWidth: '460px', margin: '0 auto 1.5rem' }}>
          Analyze this ticket with AI to automatically classify category, detect customer sentiment, assess urgency, and draft a response recommendation.
        </p>

        {canAnalyze && (
          <button
            onClick={onAnalyze}
            disabled={loading}
            className="btn btn-primary"
            style={{
              background: 'linear-gradient(135deg, var(--primary), var(--accent-purple))',
              border: 'none',
              padding: '0.75rem 1.75rem',
              fontSize: '0.95rem'
            }}
          >
            {loading ? (
              <>
                <RefreshCw size={18} className="animate-spin" />
                <span>Running AI Analysis...</span>
              </>
            ) : (
              <>
                <Sparkles size={18} />
                <span>Run AI Analysis</span>
              </>
            )}
          </button>
        )}
      </div>
    );
  }

  return (
    <div className="ai-panel">
      {/* Header */}
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', flexWrap: 'wrap', gap: '0.75rem' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
          <span className="ai-badge">
            <Sparkles size={14} />
            AI Intelligence Report
          </span>
          {analysis.isMock && (
            <span style={{
              fontSize: '0.7rem',
              fontWeight: 600,
              backgroundColor: '#fef3c7',
              color: '#b45309',
              padding: '0.2rem 0.5rem',
              borderRadius: 'var(--radius-full)',
              border: '1px solid #fde68a'
            }}>
              Mock Heuristic Mode
            </span>
          )}
        </div>

        {canAnalyze && (
          <button
            onClick={onAnalyze}
            disabled={loading}
            className="btn btn-secondary btn-sm"
            title="Re-run AI Analysis"
          >
            <RefreshCw size={14} className={loading ? 'animate-spin' : ''} />
            <span>Regenerate</span>
          </button>
        )}
      </div>

      {/* Metrics Row */}
      <div className="ai-metrics-grid">
        <div className="ai-metric-item">
          <div className="ai-metric-label">Detected Category</div>
          <div className="ai-metric-value">
            <CategoryBadge category={analysis.category} />
          </div>
        </div>

        <div className="ai-metric-item">
          <div className="ai-metric-label">Recommended Priority</div>
          <div className="ai-metric-value">
            <PriorityBadge priority={analysis.priority} />
          </div>
        </div>

        <div className="ai-metric-item">
          <div className="ai-metric-label">Customer Sentiment</div>
          <div className="ai-metric-value">
            <SentimentBadge sentiment={analysis.sentiment} />
          </div>
        </div>
      </div>

      {/* Summary */}
      <div style={{ marginBottom: '1.25rem' }}>
        <div style={{ fontSize: '0.8rem', fontWeight: 700, color: 'var(--text-secondary)', marginBottom: '0.35rem', textTransform: 'uppercase', letterSpacing: '0.03em' }}>
          Executive Issue Summary
        </div>
        <div style={{
          fontSize: '0.925rem',
          backgroundColor: 'var(--bg-surface)',
          padding: '0.85rem 1rem',
          borderRadius: 'var(--radius-md)',
          border: '1px solid #e0e7ff',
          color: 'var(--text-primary)'
        }}>
          {analysis.summary}
        </div>
      </div>

      {/* Suggested Response */}
      <div>
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '0.35rem' }}>
          <div style={{ fontSize: '0.8rem', fontWeight: 700, color: 'var(--text-secondary)', textTransform: 'uppercase', letterSpacing: '0.03em' }}>
            AI Suggested Response (Agent Review Required)
          </div>
          <button
            onClick={handleCopy}
            className="btn btn-secondary btn-sm"
            style={{ padding: '0.2rem 0.5rem', fontSize: '0.75rem' }}
          >
            {copied ? <Check size={12} color="var(--success)" /> : <Copy size={12} />}
            <span>{copied ? 'Copied' : 'Copy'}</span>
          </button>
        </div>

        <div className="ai-suggested-box">
          {analysis.suggestedResponse}
        </div>

        {/* Human-in-the-loop Guardrail Notice */}
        <div style={{
          display: 'flex',
          alignItems: 'center',
          gap: '0.5rem',
          marginTop: '0.75rem',
          fontSize: '0.8rem',
          color: '#b45309',
          backgroundColor: '#fffbeb',
          padding: '0.5rem 0.75rem',
          borderRadius: 'var(--radius-md)',
          border: '1px solid #fde68a'
        }}>
          <AlertTriangle size={15} flexShrink={0} />
          <span>
            <strong>Human Verification Notice:</strong> AI responses are suggestions only and are never sent automatically. Review and edit before replying to the customer.
          </span>
        </div>

        {/* Action Buttons */}
        {canAnalyze && onApplyResponse && (
          <div style={{ display: 'flex', gap: '0.75rem', marginTop: '1rem' }}>
            <button
              type="button"
              onClick={() => onApplyResponse(analysis.suggestedResponse)}
              className="btn btn-primary btn-sm"
            >
              Use Response in Reply Box
            </button>
          </div>
        )}
      </div>
    </div>
  );
};
